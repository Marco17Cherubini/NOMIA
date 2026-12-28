package nomia.core

import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/** Stable random identifier of a stored record. The canonical text form is safe to use as a file name. */
@JvmInline
value class Id private constructor(val value: String) {
    override fun toString(): String = value

    companion object {
        fun random(): Id = Id(Uuid.random().toHexDashString())

        /** Parses a canonical identifier; anything else, including path fragments, is rejected. */
        fun parse(text: String): Id {
            val canonical = Uuid.parseHexDash(text).toHexDashString()
            require(canonical == text) { "Identifier is not in canonical form" }
            return Id(text)
        }
    }
}
