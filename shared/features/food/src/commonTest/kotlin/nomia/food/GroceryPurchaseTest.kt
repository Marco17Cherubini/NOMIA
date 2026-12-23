package nomia.food

import kotlinx.datetime.LocalDate
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GroceryPurchaseTest {
    private val dkk = Currency("DKK")

    private fun item(price: Money) = PurchaseItem(Id.random(), "Product", Quantity.of(1, MeasurementUnit.PIECE), price)

    private fun purchase(vararg items: PurchaseItem) =
        GroceryPurchase(Id.random(), LocalDate(2026, 12, 1), dkk, items.toList())

    @Test
    fun totalIsTheSumOfTheItems() {
        assertEquals(Money(35_000, dkk), purchase(item(Money(12_000, dkk)), item(Money(23_000, dkk))).total)
    }

    @Test
    fun invalidPurchasesAreRejected() {
        val valid = item(Money(1, dkk))
        assertFailsWith<IllegalArgumentException> { purchase() }
        assertFailsWith<IllegalArgumentException> { purchase(valid, valid) }
        assertFailsWith<IllegalArgumentException> { purchase(item(Money(1, Currency("EUR")))) }
        assertFailsWith<IllegalArgumentException> { item(Money(-1, dkk)) }
        assertFailsWith<IllegalArgumentException> { valid.copy(quantity = Quantity(0, MeasurementUnit.PIECE)) }
    }
}
