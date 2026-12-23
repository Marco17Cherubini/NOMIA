package nomia.android

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import nomia.data.NomiaStore
import nomia.data.openEncryptedDatabase
import nomia.security.EncryptedFileStore
import nomia.security.KeystoreDatabaseKeyStore
import nomia.security.keyForDatabase
import okio.FileSystem
import okio.Path.Companion.toOkioPath

/** Owns the single connection to the user's data for the lifetime of the process. */
class NomiaApplication : Application() {
    private val openLock = Mutex()
    private var store: NomiaStore? = null

    suspend fun store(): NomiaStore = openLock.withLock { store ?: open().also { store = it } }

    private suspend fun open(): NomiaStore =
        withContext(Dispatchers.IO) {
            val databaseExists = getDatabasePath(DATABASE_NAME).exists()
            val key = KeystoreDatabaseKeyStore(this@NomiaApplication).keyForDatabase(databaseExists)
            val driver = openEncryptedDatabase(this@NomiaApplication, DATABASE_NAME, key)
            val attachments =
                EncryptedFileStore(FileSystem.SYSTEM, noBackupFilesDir.resolve("attachments").toOkioPath())
            NomiaStore(driver, attachments, Dispatchers.IO).also { it.removeLeftoverFiles() }
        }

    private companion object {
        const val DATABASE_NAME = "nomia.db"
    }
}
