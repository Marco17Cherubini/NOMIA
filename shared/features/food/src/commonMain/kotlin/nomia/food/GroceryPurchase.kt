package nomia.food

import kotlinx.datetime.LocalDate
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.inventory.Batch
import nomia.inventory.Quantity

data class PurchaseItem(
    val id: Id,
    val productName: String,
    val quantity: Quantity,
    val price: Money,
    val expiresOn: LocalDate? = null,
) {
    init {
        require(productName.isNotBlank()) { "Product name is required" }
        require(quantity.thousandths > 0) { "Purchased quantity must be positive" }
        require(price.minorUnits >= 0) { "Price cannot be negative" }
    }
}

/** One receipt. Its total is derived from its items, so it cannot disagree with them. */
data class GroceryPurchase(
    val id: Id,
    val purchasedOn: LocalDate,
    val currency: Currency,
    val items: List<PurchaseItem>,
) {
    init {
        require(items.isNotEmpty()) { "A purchase needs at least one item" }
        require(items.all { it.price.currency == currency }) { "All prices must use the currency of the receipt" }
        require(items.distinctBy(PurchaseItem::id).size == items.size) { "Duplicate item identifier" }
    }

    val total: Money get() = items.fold(Money.zero(currency)) { sum, item -> sum + item.price }
}

interface GroceryRepository {
    /** Stores a new purchase and adds one inventory batch per item. */
    suspend fun register(purchase: GroceryPurchase)

    /**
     * Corrects the spending record of a purchase. Stock is corrected separately, because some of it may already
     * have been consumed.
     */
    suspend fun correct(purchase: GroceryPurchase)

    /** Deletes the spending record. Stock at home is kept. */
    suspend fun delete(purchaseId: Id)

    suspend fun find(purchaseId: Id): GroceryPurchase?

    suspend fun batches(): List<Batch>

    /** Takes [amount] out of one batch; fails without changes when the batch does not hold enough. */
    suspend fun consume(batchId: Id, amount: Quantity): Batch
}
