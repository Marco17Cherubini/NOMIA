package nomia.inventory

import kotlinx.datetime.LocalDate
import nomia.core.Id
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BatchTest {
    private fun pieces(count: Long) = Quantity.of(count, MeasurementUnit.PIECE)

    private fun eggs(count: Long, expiresOn: LocalDate?) = Batch(Id.random(), "Eggs", pieces(count), expiresOn)

    @Test
    fun consumingMoreThanAvailableFails() {
        assertFailsWith<IllegalArgumentException> { eggs(6, null).consume(pieces(7)) }
        assertEquals(pieces(0), eggs(6, null).consume(pieces(6)).remaining)
    }

    @Test
    fun unitsAreNeverMixed() {
        assertFailsWith<IllegalArgumentException> { eggs(6, null).consume(Quantity.of(1, MeasurementUnit.GRAM)) }
    }

    @Test
    fun negativeQuantitiesAreRejected() {
        assertFailsWith<IllegalArgumentException> { Quantity(-1, MeasurementUnit.PIECE) }
    }

    @Test
    fun earliestExpiryIsSuggestedFirst() {
        val undated = eggs(6, null)
        val late = eggs(6, LocalDate(2027, 1, 9))
        val early = eggs(6, LocalDate(2027, 1, 4))
        val empty = eggs(0, LocalDate(2027, 1, 1))

        assertEquals(listOf(early, late, undated), listOf(undated, late, empty, early).inConsumptionOrder())
    }
}
