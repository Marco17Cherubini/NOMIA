package nomia.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MoneyTest {
    private val dkk = Currency("DKK")
    private val eur = Currency("EUR")

    @Test
    fun totalsKeepCurrenciesApart() {
        val amounts = listOf(Money(12_000, dkk), Money(500, eur), Money(23_000, dkk))

        assertEquals(mapOf(dkk to Money(35_000, dkk), eur to Money(500, eur)), amounts.totalsByCurrency())
    }

    @Test
    fun addingDifferentCurrenciesFails() {
        assertFailsWith<IllegalArgumentException> { Money(1, dkk) + Money(1, eur) }
    }

    @Test
    fun overflowFailsInsteadOfWrapping() {
        assertFailsWith<ArithmeticException> { Money(Long.MAX_VALUE, dkk) + Money(1, dkk) }
        assertFailsWith<ArithmeticException> { Money(Long.MIN_VALUE, dkk) + Money(-1, dkk) }
        assertEquals(Money(-1, dkk), Money(Long.MAX_VALUE, dkk) + Money(Long.MIN_VALUE, dkk))
    }

    @Test
    fun currencyCodeIsValidated() {
        for (code in listOf("", "dkk", "DK", "DKKK", "D1K")) {
            assertFailsWith<IllegalArgumentException> { Currency(code) }
        }
    }
}
