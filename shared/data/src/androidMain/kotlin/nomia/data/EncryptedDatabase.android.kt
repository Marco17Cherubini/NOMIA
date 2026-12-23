package nomia.data

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import net.zetetic.database.Logger
import net.zetetic.database.NoopTarget
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import nomia.data.db.NomiaDatabase
import nomia.security.SecretKey
import nomia.security.toHex

/** Opens the database with SQLCipher, or fails; there is no unencrypted alternative. */
fun openEncryptedDatabase(context: Context, name: String, key: SecretKey): SqlDriver {
    System.loadLibrary("sqlcipher")
    // The library would otherwise write statements and errors to the system log.
    Logger.setTarget(NoopTarget())
    val rawKey = "x'${key.toHex()}'".encodeToByteArray()
    return AndroidSqliteDriver(
        schema = NomiaDatabase.Schema,
        context = context,
        name = name,
        factory = SupportOpenHelperFactory(rawKey, null, true),
        callback = EncryptedCallback,
    )
}

private object EncryptedCallback : AndroidSqliteDriver.Callback(NomiaDatabase.Schema) {
    override fun onConfigure(db: SupportSQLiteDatabase) {
        val isEncrypted = db.query("PRAGMA cipher_version").use { it.moveToFirst() && !it.getString(0).isNullOrEmpty() }
        check(isEncrypted) { "SQLCipher is not active: refusing to open an unencrypted database" }
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCorruption(db: SupportSQLiteDatabase) {
        // The default deletes the database. A wrong key looks like corruption, so the file must be kept.
        error("The database cannot be read")
    }
}
