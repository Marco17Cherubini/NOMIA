package nomia.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import co.touchlab.sqliter.DatabaseConfiguration
import co.touchlab.sqliter.DatabaseConnection
import co.touchlab.sqliter.withStatement
import nomia.data.db.NomiaDatabase
import nomia.security.SecretKey
import nomia.security.toHex

/**
 * Opens the encrypted database in [directory]. The application must be linked with SQLCipher.
 *
 * The system SQLite silently ignores keys and would store plaintext. Every connection therefore proves that
 * SQLCipher is present before it is used; without it, opening fails.
 */
fun openEncryptedDatabase(directory: String, name: String, key: SecretKey): SqlDriver =
    NativeSqliteDriver(
        schema = NomiaDatabase.Schema,
        name = name,
        onConfiguration = { configuration ->
            configuration.copy(
                extendedConfig =
                    DatabaseConfiguration.Extended(foreignKeyConstraints = true, basePath = directory),
                lifecycleConfig = DatabaseConfiguration.Lifecycle(onCreateConnection = ::requireSqlCipher),
                encryptionConfig = DatabaseConfiguration.Encryption(key = "x'${key.toHex()}'"),
            )
        },
    )

private fun requireSqlCipher(connection: DatabaseConnection) {
    val isPresent = connection.withStatement("PRAGMA cipher_version") { query().next() }
    if (!isPresent) {
        connection.close()
        error("SQLCipher is not linked: refusing to open an unencrypted database")
    }
}
