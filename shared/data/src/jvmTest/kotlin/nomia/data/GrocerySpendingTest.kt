package nomia.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.finance.VariableSpending
import nomia.food.GroceryPurchase
import nomia.food.PurchaseItem
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GrocerySpendingTest {
    private val dkk = Currency("DKK")
    private val december = YearMonth(2026, 12)

    private fun pieces(count: Long) = Quantity.of(count, MeasurementUnit.PIECE)

    private fun item(name: String, kroner: Long, currency: Currency = dkk, expiresOn: LocalDate? = null) =
        PurchaseItem(Id.random(), name, pieces(6), Money(kroner * 100, currency), expiresOn)

    private fun purchase(date: LocalDate, vararg items: PurchaseItem) =
        GroceryPurchase(Id.random(), date, items.first().price.currency, items.toList())

    private suspend fun NomiaStore.spending(month: YearMonth = december) =
        VariableSpending(grocerySpending).forMonth(month).mapValues { it.value.minorUnits / 100 }

    /** Acceptance scenario 03. */
    @Test
    fun receiptIsCountedExactlyOnceThroughItsWholeLife() =
        withInstallation { installation ->
            val productA = item("Product A", 120)
            val productB = item("Product B", 230)
            val receipt = purchase(LocalDate(2026, 12, 5), productA, productB)
            installation.open().groceries.register(receipt)

            val store = installation.open()
            repeat(3) { assertEquals(mapOf(dkk to 350L), store.spending()) }

            store.groceries.consume(store.groceries.batches().first().id, pieces(6))
            assertEquals(mapOf(dkk to 350L), store.spending())

            val corrected = receipt.copy(items = listOf(productA, productB.copy(price = Money(18_000, dkk))))
            store.groceries.correct(corrected)
            assertEquals(mapOf(dkk to 300L), store.spending())
            assertEquals(corrected, store.groceries.find(receipt.id))

            store.groceries.delete(receipt.id)
            assertEquals(emptyMap(), store.spending())
            assertEquals(2, store.groceries.batches().size)
        }

    @Test
    fun registeringTheSameReceiptTwiceFailsWithoutSideEffects() =
        withInstallation { installation ->
            val store = installation.open()
            val receipt = purchase(LocalDate(2026, 12, 5), item("Product", 100))
            store.groceries.register(receipt)

            assertFailsWith<java.sql.SQLException> { store.groceries.register(receipt) }

            assertEquals(mapOf(dkk to 100L), store.spending())
            assertEquals(1, store.groceries.batches().size)
        }

    @Test
    fun monthBoundariesAndCurrenciesAreRespected() =
        withInstallation { installation ->
            val store = installation.open()
            val eur = Currency("EUR")
            store.groceries.register(purchase(LocalDate(2026, 11, 30), item("November", 1)))
            store.groceries.register(purchase(LocalDate(2026, 12, 1), item("First day", 2)))
            store.groceries.register(purchase(LocalDate(2026, 12, 31), item("Last day", 4)))
            store.groceries.register(purchase(LocalDate(2026, 12, 31), item("Abroad", 8, eur)))
            store.groceries.register(purchase(LocalDate(2027, 1, 1), item("January", 16)))

            assertEquals(mapOf(dkk to 6L, eur to 8L), store.spending())
            assertEquals(mapOf(dkk to 1L), store.spending(YearMonth(2026, 11)))
        }

    /** Acceptance scenario 04. */
    @Test
    fun batchesOfOneProductStayIndependent() =
        withInstallation { installation ->
            val store = installation.open()
            val early = LocalDate(2027, 1, 4)
            val late = LocalDate(2027, 1, 9)
            store.groceries.register(purchase(LocalDate(2026, 12, 5), item("Eggs", 20, expiresOn = early)))
            store.groceries.register(purchase(LocalDate(2026, 12, 9), item("Eggs", 20, expiresOn = late)))

            val batch = store.groceries.batches().single { it.expiresOn == early }
            store.groceries.consume(batch.id, pieces(2))
            assertFailsWith<IllegalArgumentException> { store.groceries.consume(batch.id, pieces(5)) }

            val remaining = installation.open().groceries.batches().associate { it.expiresOn to it.remaining }
            assertEquals(mapOf<LocalDate?, Quantity>(early to pieces(4), late to pieces(6)), remaining)
        }
}
