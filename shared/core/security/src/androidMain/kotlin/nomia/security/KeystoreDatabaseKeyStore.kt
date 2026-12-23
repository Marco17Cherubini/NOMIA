package nomia.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

/**
 * Stores the database key encrypted by a key that never leaves the Android Keystore.
 *
 * The encrypted copy lives in the directory Android excludes from its own backups, because it would be useless on
 * another device.
 */
class KeystoreDatabaseKeyStore(context: Context) : DatabaseKeyStore {
    private val file = AtomicFile(context.noBackupFilesDir.resolve("database-key"))
    private val keystore = KeyStore.getInstance(PROVIDER).apply { load(null) }

    override fun load(): SecretKey? {
        if (!file.baseFile.exists()) return null
        try {
            val stored = file.readFully()
            val wrappingKey =
                keystore.getKey(ALIAS, null)
                    ?: throw DatabaseKeyUnavailableException("The key protecting the database key is missing")
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, wrappingKey, GCMParameterSpec(TAG_BITS, stored, 0, NONCE_BYTES))
            return SecretKey(cipher.doFinal(stored, NONCE_BYTES, stored.size - NONCE_BYTES))
        } catch (failure: GeneralSecurityException) {
            throw DatabaseKeyUnavailableException("The stored key cannot be decrypted", failure)
        } catch (failure: IOException) {
            throw DatabaseKeyUnavailableException("The stored key cannot be read", failure)
        }
    }

    override fun save(key: SecretKey) {
        check(!file.baseFile.exists()) { "A key in use must not be overwritten" }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, createWrappingKey())
        val encrypted = cipher.doFinal(key.toByteArray())
        val stream = file.startWrite()
        try {
            stream.write(cipher.iv)
            stream.write(encrypted)
            file.finishWrite(stream)
        } catch (failure: IOException) {
            file.failWrite(stream)
            throw failure
        }
    }

    private fun createWrappingKey(): java.security.Key {
        val specification =
            KeyGenParameterSpec
                .Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(SecretKey.SIZE_IN_BYTES * 8)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        return KeyGenerator
            .getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
            .apply { init(specification) }
            .generateKey()
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val ALIAS = "nomia-database-key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val NONCE_BYTES = 12
        const val TAG_BITS = 128
    }
}
