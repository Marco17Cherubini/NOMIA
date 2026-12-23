package nomia.core

import kotlin.jvm.JvmInline

/** ISO 4217 alphabetic currency code. */
@JvmInline
value class Currency(val code: String) {
    init {
        require(code.length == 3 && code.all { it in 'A'..'Z' }) { "Currency code must be three uppercase letters" }
    }

    override fun toString(): String = code
}

/** An exact amount in the minor unit of its currency, for example øre for DKK. */
data class Money(val minorUnits: Long, val currency: Currency) {
    /** Adds an amount of the same currency; overflow and mixed currencies are errors. */
    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add amounts in different currencies" }
        val sum = minorUnits + other.minorUnits
        val overflowed = (minorUnits xor sum) and (other.minorUnits xor sum) < 0
        if (overflowed) throw ArithmeticException("Monetary amount out of range")
        return Money(sum, currency)
    }

    companion object {
        fun zero(currency: Currency): Money = Money(0, currency)
    }
}

/** Sums amounts per currency. Different currencies are never merged into one total. */
fun Iterable<Money>.totalsByCurrency(): Map<Currency, Money> =
    groupBy(Money::currency).mapValues { (currency, amounts) -> amounts.fold(Money.zero(currency), Money::plus) }
