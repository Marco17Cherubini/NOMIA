package nomia.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.data.db.NomiaDatabase
import nomia.finance.GrocerySpendingReader
import nomia.food.GroceryPurchase
import nomia.food.GroceryRepository
import nomia.food.PurchaseItem
import nomia.inventory.Batch
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity

internal class SqlGroceryRepository(private val storage: Storage) : GroceryRepository {
    override suspend fun register(purchase: GroceryPurchase) =
        storage.write {
            transaction {
                insertPurchase(purchase)
                purchase.items.forEach { insertBatch(Batch(Id.random(), it.productName, it.quantity, it.expiresOn)) }
            }
        }

    override suspend fun correct(purchase: GroceryPurchase) =
        storage.write {
            transaction {
                val id = purchase.id.value
                val stored = groceryQueries.selectPurchase(id).executeAsOneOrNull()
                requireNotNull(stored) { "Unknown purchase" }
                groceryQueries.updatePurchase(purchase.purchasedOn.toString(), purchase.currency.code, id)
                groceryQueries.deleteItems(id)
                insertItems(purchase)
            }
        }

    override suspend fun delete(purchaseId: Id) =
        storage.write { groceryQueries.deletePurchase(purchaseId.value).let {} }

    override suspend fun find(purchaseId: Id): GroceryPurchase? =
        storage.read {
            transactionWithResult {
                groceryQueries.selectPurchase(purchaseId.value, ::purchase).executeAsOneOrNull()
            }
        }

    override suspend fun batches(): List<Batch> = storage.read { groceryQueries.selectBatches(::batch).executeAsList() }

    override suspend fun consume(batchId: Id, amount: Quantity): Batch =
        storage.write {
            transactionWithResult {
                val stored = groceryQueries.selectBatch(batchId.value, ::batch).executeAsOneOrNull()
                val updated = requireNotNull(stored) { "Unknown batch" }.consume(amount)
                groceryQueries.updateRemaining(updated.remaining.thousandths, batchId.value)
                updated
            }
        }
}

/** Serves Personal Finance. It reads receipt totals and nothing else. */
internal class SqlGrocerySpendingReader(private val storage: Storage) : GrocerySpendingReader {
    override suspend fun receiptTotals(month: YearMonth): List<Money> =
        storage.read {
            groceryQueries
                .receiptTotals(month.firstDay.toString(), month.lastDay.toString()) { currency, total ->
                    Money(total, Currency(currency))
                }.executeAsList()
        }
}

internal fun NomiaDatabase.storedPurchases(): List<GroceryPurchase> =
    groceryQueries.selectAllPurchases(::purchase).executeAsList()

internal fun NomiaDatabase.insertPurchase(purchase: GroceryPurchase) {
    groceryQueries.insertPurchase(purchase.id.value, purchase.purchasedOn.toString(), purchase.currency.code)
    insertItems(purchase)
}

internal fun NomiaDatabase.insertBatch(batch: Batch) {
    groceryQueries.insertBatch(
        id = batch.id.value,
        product_name = batch.productName,
        remaining_thousandths = batch.remaining.thousandths,
        unit = batch.remaining.unit.name,
        expires_on = batch.expiresOn?.toString(),
    )
}

private fun NomiaDatabase.insertItems(purchase: GroceryPurchase) {
    purchase.items.forEachIndexed { position, item ->
        groceryQueries.insertItem(
            id = item.id.value,
            purchase_id = purchase.id.value,
            position = position.toLong(),
            product_name = item.productName,
            quantity_thousandths = item.quantity.thousandths,
            unit = item.quantity.unit.name,
            price_minor = item.price.minorUnits,
            expires_on = item.expiresOn?.toString(),
        )
    }
}

private fun NomiaDatabase.purchase(id: String, purchasedOn: String, currencyCode: String): GroceryPurchase {
    val currency = Currency(currencyCode)
    val items =
        groceryQueries
            .selectItems(id) { itemId, name, thousandths, unit, price, expiresOn ->
                PurchaseItem(
                    id = Id.parse(itemId),
                    productName = name,
                    quantity = Quantity(thousandths, MeasurementUnit.valueOf(unit)),
                    price = Money(price, currency),
                    expiresOn = expiresOn?.let(LocalDate::parse),
                )
            }.executeAsList()
    return GroceryPurchase(Id.parse(id), LocalDate.parse(purchasedOn), currency, items)
}

internal fun batch(id: String, name: String, thousandths: Long, unit: String, expiresOn: String?): Batch =
    Batch(Id.parse(id), name, Quantity(thousandths, MeasurementUnit.valueOf(unit)), expiresOn?.let(LocalDate::parse))
