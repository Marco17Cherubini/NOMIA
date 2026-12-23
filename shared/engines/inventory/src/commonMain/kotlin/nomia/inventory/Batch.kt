package nomia.inventory

import kotlinx.datetime.LocalDate
import nomia.core.Id

/** Stock of one product acquired together. Batches of the same product keep their own quantity and expiry. */
data class Batch(
    val id: Id,
    val productName: String,
    val remaining: Quantity,
    val expiresOn: LocalDate?,
) {
    init {
        require(productName.isNotBlank()) { "Product name is required" }
    }

    fun consume(amount: Quantity): Batch = copy(remaining = remaining - amount)
}

/** First expired, first out: batches with stock, earliest expiry first and undated batches last. */
fun Iterable<Batch>.inConsumptionOrder(): List<Batch> =
    filter { it.remaining.thousandths > 0 }
        .sortedWith(compareBy(nullsLast<LocalDate>()) { it.expiresOn })
