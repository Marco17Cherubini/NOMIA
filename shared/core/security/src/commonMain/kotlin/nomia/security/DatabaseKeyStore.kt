package nomia.security

/** The stored key cannot be used. The existing database must be kept and recovered from a backup, not replaced. */
class DatabaseKeyUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Keeps the database key in protected platform storage, bound to this device.
 *
 * Backups never contain this key; they use an independent recovery code.
 */
interface DatabaseKeyStore {
    /** The stored key, or null when none was ever created. */
    fun load(): SecretKey?

    fun save(key: SecretKey)
}

/**
 * Returns the key for the local database and creates it only for a new installation. A missing key next to an
 * existing database is an error: a new key could never open it.
 */
fun DatabaseKeyStore.keyForDatabase(databaseExists: Boolean): SecretKey {
    load()?.let { return it }
    if (databaseExists) throw DatabaseKeyUnavailableException("The key of the existing database is missing")
    return SecretKey.random().also(::save)
}
