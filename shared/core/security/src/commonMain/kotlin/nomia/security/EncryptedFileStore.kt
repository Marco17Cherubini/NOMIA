package nomia.security

import okio.ByteString.Companion.toByteString
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.use

/**
 * Stores each file encrypted with its own key. Callers keep the keys in the encrypted database, so removing a key
 * makes the file unreadable even if its bytes remain on the storage medium.
 *
 * File names must come from generated identifiers, never from user input.
 */
class EncryptedFileStore(private val fileSystem: FileSystem, private val directory: Path) {
    fun write(name: String, key: SecretKey, content: ByteArray) {
        val target = path(name)
        val temporary = directory / "$name$TEMPORARY_SUFFIX"
        fileSystem.createDirectories(directory)
        try {
            fileSystem.openReadWrite(temporary, mustCreate = true).use { handle ->
                val sealed = AuthenticatedEncryption.seal(key, content, name.encodeToByteArray())
                handle.write(0, sealed, 0, sealed.size)
                handle.flush()
            }
            fileSystem.atomicMove(temporary, target)
        } catch (failure: IOException) {
            fileSystem.delete(temporary)
            throw failure
        }
    }

    fun read(name: String, key: SecretKey): ByteArray {
        val sealed = fileSystem.read(path(name)) { readByteArray() }
        return AuthenticatedEncryption.open(key, sealed, name.encodeToByteArray())
    }

    fun delete(name: String) = fileSystem.delete(path(name))

    /** Removes files left behind by interrupted operations. */
    fun retainOnly(names: Set<String>) {
        fileSystem.listOrNull(directory).orEmpty().filter { it.name !in names }.forEach { fileSystem.delete(it) }
    }

    private fun path(name: String): Path {
        require(NAME.matches(name)) { "Invalid file name" }
        return directory / name
    }

    private companion object {
        const val TEMPORARY_SUFFIX = ".tmp"
        val NAME = Regex("[0-9a-f-]{36}")
    }
}

/** Lowercase hexadecimal form, used to pass raw keys to SQLCipher. */
fun SecretKey.toHex(): String = toByteArray().toByteString().hex()
