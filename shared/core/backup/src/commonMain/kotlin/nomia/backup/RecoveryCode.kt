package nomia.backup

import dev.whyoleg.cryptography.random.CryptographyRandom
import okio.ByteString.Companion.encodeUtf8

/**
 * The credential that opens a backup: 130 random bits plus a checksum, written as seven groups of four characters.
 *
 * It is generated rather than chosen, so a stolen backup cannot be opened by guessing. The checksum catches typing
 * mistakes before a restore starts. NOMIA does not store the code: without it, a backup is permanently unreadable.
 */
class RecoveryCode private constructor(private val characters: String) {
    /** The form to show to the user, for example on the "write this down" screen. */
    fun reveal(): String = characters.chunked(GROUP_SIZE).joinToString("-")

    internal fun secret(): ByteArray = characters.take(RANDOM_CHARACTERS).encodeToByteArray()

    override fun toString(): String = "RecoveryCode(redacted)"

    companion object {
        // Crockford's Base32: no I, L, O or U.
        private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
        private const val RANDOM_CHARACTERS = 26
        private const val CHECK_CHARACTERS = 2
        private const val GROUP_SIZE = 4

        fun generate(): RecoveryCode {
            // 256 is a multiple of 32, so the remainder is uniformly distributed.
            val random = CryptographyRandom.nextBytes(RANDOM_CHARACTERS).map { ALPHABET[it.mod(ALPHABET.length)] }
            return random.joinToString("").let { RecoveryCode(it + checksum(it)) }
        }

        /** Reads a typed code, ignoring case, spaces and dashes. Returns null when it cannot be a valid code. */
        fun parse(text: String): RecoveryCode? {
            val characters =
                text
                    .uppercase()
                    .filterNot { it == '-' || it.isWhitespace() }
                    .map { AMBIGUOUS[it] ?: it }
                    .joinToString("")
            val isValid =
                characters.length == RANDOM_CHARACTERS + CHECK_CHARACTERS &&
                    characters.all { it in ALPHABET } &&
                    characters.endsWith(checksum(characters.take(RANDOM_CHARACTERS)))
            return if (isValid) RecoveryCode(characters) else null
        }

        private val AMBIGUOUS = mapOf('O' to '0', 'I' to '1', 'L' to '1')

        private fun checksum(random: String): String {
            val digest = random.encodeUtf8().sha256()
            return (0 until CHECK_CHARACTERS).map { ALPHABET[digest[it].mod(ALPHABET.length)] }.joinToString("")
        }
    }
}
