package nomia.inventory

/** Base units of the three supported dimensions. Values of different units are never converted into each other. */
enum class MeasurementUnit { GRAM, MILLILITRE, PIECE }

/** A nonnegative exact quantity, stored in thousandths of its unit so that fractions stay exact. */
data class Quantity(val thousandths: Long, val unit: MeasurementUnit) : Comparable<Quantity> {
    init {
        require(thousandths >= 0) { "Quantity cannot be negative" }
    }

    override fun compareTo(other: Quantity): Int {
        requireSameUnit(other)
        return thousandths.compareTo(other.thousandths)
    }

    /** Subtracts [other]; taking more than is available is an error, so stock can never become negative. */
    operator fun minus(other: Quantity): Quantity {
        requireSameUnit(other)
        require(other.thousandths <= thousandths) { "Not enough quantity available" }
        return copy(thousandths = thousandths - other.thousandths)
    }

    private fun requireSameUnit(other: Quantity) {
        require(unit == other.unit) { "Quantities have different units" }
    }

    companion object {
        fun of(wholeUnits: Long, unit: MeasurementUnit): Quantity {
            require(wholeUnits in 0..Long.MAX_VALUE / 1_000) { "Quantity out of range" }
            return Quantity(wholeUnits * 1_000, unit)
        }
    }
}
