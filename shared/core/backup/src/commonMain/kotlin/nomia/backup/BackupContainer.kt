package nomia.backup

import dev.whyoleg.cryptography.BinarySize.Companion.bytes
import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.HKDF
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.random.CryptographyRandom
import nomia.security.AuthenticatedEncryption
import nomia.security.DecryptionFailedException
import nomia.security.SecretKey
import okio.Buffer
import okio.BufferedSink
import okio.BufferedSource
import okio.ByteString.Companion.encodeUtf8
import okio.EOFException

sealed class BackupException(message: String) : Exception(message) {
    class NotABackup : BackupException("The file is not a NOMIA backup")

    class UnsupportedVersion(val version: Int) : BackupException("Backup version $version is not supported")

    /** The two causes cannot be told apart, because both make authentication fail. */
    class WrongCodeOrDamaged : BackupException("The recovery code is wrong or the backup is damaged")

    /** The container is authentic but its content breaks the application's rules. */
    class InvalidContent : BackupException("The backup content is not valid")
}

/*
 * Container format, version 1 (integers are big endian):
 *
 *   magic "NOMIABAK" | version: u16 | salt: 32 bytes | record ... | final record
 *   record = length: u32 | nonce, AES-256-GCM ciphertext and tag
 *
 * The key is HKDF-SHA-256(recovery code, salt). Every record authenticates the header, its position and whether it
 * is the final one, so records cannot be modified, reordered, removed or taken from another backup.
 */
private val MAGIC = "NOMIABAK".encodeUtf8()
private const val VERSION = 1
private const val SALT_BYTES = 32
private const val SEALING_OVERHEAD = 28

private class RecordKeys(private val header: ByteArray, salt: ByteArray, code: RecoveryCode) {
    val key =
        SecretKey(
            CryptographyProvider.Default
                .get(HKDF)
                .secretDerivation(SHA256, SecretKey.SIZE_IN_BYTES.bytes, salt, "NOMIA backup v1".encodeToByteArray())
                .deriveSecretToByteArrayBlocking(code.secret()),
        )
    private var position = 0

    fun nextContext(isFinal: Boolean): ByteArray =
        Buffer()
            .write(header)
            .writeInt(position++)
            .writeByte(if (isFinal) 1 else 0)
            .readByteArray()
}

/** Writes an encrypted backup. It is only complete after [finish]. */
class BackupWriter(private val sink: BufferedSink, code: RecoveryCode) {
    private val keys: RecordKeys

    init {
        val salt = CryptographyRandom.nextBytes(SALT_BYTES)
        val header = Buffer().write(MAGIC).writeShort(VERSION).write(salt).readByteArray()
        sink.write(header)
        keys = RecordKeys(header, salt, code)
    }

    fun write(record: ByteArray) {
        require(record.size <= MAX_RECORD_BYTES) { "Backup record is too large" }
        writeSealed(record, isFinal = false)
    }

    fun finish() {
        writeSealed(ByteArray(0), isFinal = true)
        sink.flush()
    }

    private fun writeSealed(record: ByteArray, isFinal: Boolean) {
        val sealed = AuthenticatedEncryption.seal(keys.key, record, keys.nextContext(isFinal))
        sink.writeInt(sealed.size)
        sink.write(sealed)
    }

    companion object {
        /** Bounds the memory a malicious file can make the reader allocate. */
        const val MAX_RECORD_BYTES = 64 * 1024 * 1024
    }
}

/** Reads an encrypted backup. The content may only be trusted as a whole after [finish] succeeds. */
class BackupReader(private val source: BufferedSource, code: RecoveryCode) {
    private val keys: RecordKeys

    init {
        val headerSize = MAGIC.size + Short.SIZE_BYTES + SALT_BYTES
        if (!source.rangeEquals(0, MAGIC)) throw BackupException.NotABackup()
        if (!source.request(MAGIC.size + Short.SIZE_BYTES.toLong())) throw BackupException.WrongCodeOrDamaged()
        val version = source.peek().apply { skip(MAGIC.size.toLong()) }.readShort().toInt() and 0xFFFF
        if (version != VERSION) throw BackupException.UnsupportedVersion(version)
        if (!source.request(headerSize.toLong())) throw BackupException.WrongCodeOrDamaged()
        val header = source.readByteArray(headerSize.toLong())
        keys = RecordKeys(header, header.copyOfRange(headerSize - SALT_BYTES, headerSize), code)
    }

    fun read(): ByteArray = readSealed(isFinal = false)

    fun finish() {
        readSealed(isFinal = true)
        if (!source.exhausted()) throw BackupException.WrongCodeOrDamaged()
    }

    private fun readSealed(isFinal: Boolean): ByteArray =
        try {
            val size = source.readInt()
            if (size !in SEALING_OVERHEAD..BackupWriter.MAX_RECORD_BYTES + SEALING_OVERHEAD) {
                throw BackupException.WrongCodeOrDamaged()
            }
            AuthenticatedEncryption.open(keys.key, source.readByteArray(size.toLong()), keys.nextContext(isFinal))
        } catch (_: EOFException) {
            throw BackupException.WrongCodeOrDamaged()
        } catch (_: DecryptionFailedException) {
            throw BackupException.WrongCodeOrDamaged()
        }
}
