package nomia.security

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthenticatedEncryptionTest {
    private val key = SecretKey.random()
    private val plaintext = "synthetic content".encodeToByteArray()
    private val context = "context".encodeToByteArray()

    @Test
    fun sealedDataOpensWithTheSameKeyAndContext() {
        val sealed = AuthenticatedEncryption.seal(key, plaintext, context)

        assertContentEquals(plaintext, AuthenticatedEncryption.open(key, sealed, context))
        assertFalse(sealed.decodeToString().contains("synthetic"))
        assertFalse(sealed.contentEquals(AuthenticatedEncryption.seal(key, plaintext, context)))
    }

    @Test
    fun anyChangeIsDetected() {
        val sealed = AuthenticatedEncryption.seal(key, plaintext, context)

        fun assertRejected(key: SecretKey, data: ByteArray, context: ByteArray) {
            assertFailsWith<DecryptionFailedException> { AuthenticatedEncryption.open(key, data, context) }
        }
        assertRejected(SecretKey.random(), sealed, context)
        assertRejected(key, sealed, "other".encodeToByteArray())
        for (index in sealed.indices) {
            assertRejected(key, sealed.copyOf().also { it[index] = (it[index] + 1).toByte() }, context)
        }
        for (size in listOf(0, 1, 27, sealed.size - 1)) assertRejected(key, sealed.copyOf(size), context)
    }

    @Test
    fun keyMaterialIsNotPrinted() {
        assertTrue("redacted" in key.toString())
        assertFalse(key.toHex() in key.toString())
    }
}
