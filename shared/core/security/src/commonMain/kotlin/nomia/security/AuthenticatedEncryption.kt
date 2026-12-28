package nomia.security

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES

/** The data was not produced with this key and context, or it has been modified. */
class DecryptionFailedException : Exception("Data could not be authenticated")

/**
 * AES-256-GCM with a random nonce, provided by the platform's cryptography library.
 *
 * The context is authenticated but not stored. Opening with a different context fails, which prevents valid
 * ciphertext from being moved to another place.
 */
object AuthenticatedEncryption {
    private const val NONCE_AND_TAG_BYTES = 12 + 16

    fun seal(key: SecretKey, plaintext: ByteArray, context: ByteArray): ByteArray =
        cipher(key).encryptBlocking(plaintext, context)

    fun open(key: SecretKey, sealed: ByteArray, context: ByteArray): ByteArray {
        if (sealed.size < NONCE_AND_TAG_BYTES) throw DecryptionFailedException()
        // Platform providers report a failed authentication with different exception types.
        return runCatching { cipher(key).decryptBlocking(sealed, context) }
            .getOrElse { if (it is Exception) throw DecryptionFailedException() else throw it }
    }

    private fun cipher(key: SecretKey) =
        CryptographyProvider.Default
            .get(AES.GCM)
            .keyDecoder()
            .decodeFromByteArrayBlocking(AES.Key.Format.RAW, key.toByteArray())
            .cipher()
}
