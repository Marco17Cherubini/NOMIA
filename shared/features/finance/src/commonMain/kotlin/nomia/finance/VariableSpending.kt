package nomia.finance

import kotlinx.datetime.YearMonth
import nomia.core.Currency
import nomia.core.Money
import nomia.core.totalsByCurrency

/**
 * The only grocery information Personal Finance can see: receipt totals of one month.
 *
 * The interface has no write operation and exposes neither products nor stock.
 */
fun interface GrocerySpendingReader {
    suspend fun receiptTotals(month: YearMonth): List<Money>
}

/**
 * Variable spending per currency.
 *
 * It is computed from the owning records on every read. Nothing is copied into Finance, so a receipt cannot be
 * counted twice and corrections need no synchronization.
 */
class VariableSpending(private val groceries: GrocerySpendingReader) {
    suspend fun forMonth(month: YearMonth): Map<Currency, Money> = groceries.receiptTotals(month).totalsByCurrency()
}
