package nomia.data

import app.cash.sqldelight.db.SqlDriver
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import nomia.data.db.NomiaDatabase
import nomia.documents.DocumentRepository
import nomia.finance.GrocerySpendingReader
import nomia.food.GroceryRepository
import nomia.security.EncryptedFileStore
import nomia.workspace.WorkspaceRepository

/**
 * Entry point of the data layer. The application shell creates it and hands each module only the interface that
 * belongs to that module.
 *
 * @param driver an open connection to an encrypted database
 * @param ioDispatcher runs every database and file operation, keeping them off the UI thread
 */
class NomiaStore(driver: SqlDriver, files: EncryptedFileStore, ioDispatcher: CoroutineDispatcher) {
    private val storage = Storage(NomiaDatabase(driver), files, ioDispatcher)

    val workspace: WorkspaceRepository = SqlWorkspaceRepository(storage)
    val groceries: GroceryRepository = SqlGroceryRepository(storage)
    val grocerySpending: GrocerySpendingReader = SqlGrocerySpendingReader(storage)
    val documents: DocumentRepository = SqlDocumentRepository(storage)
    val backup: BackupService = BackupService(storage)

    /** Call once at start, before other operations: removes files that an interrupted operation left behind. */
    suspend fun removeLeftoverFiles() = storage.write { storage.removeUnreferencedFiles() }
}

/** Shared access rules for the repositories: one writer at a time, always inside a transaction when it matters. */
internal class Storage(
    val database: NomiaDatabase,
    val files: EncryptedFileStore,
    private val dispatcher: CoroutineDispatcher,
) {
    private val writeLock = Mutex()

    suspend fun <T> read(block: NomiaDatabase.() -> T): T = withContext(dispatcher) { database.block() }

    /** Serializes operations that change data, including those that also change files. */
    suspend fun <T> write(block: NomiaDatabase.() -> T): T =
        writeLock.withLock { withContext(dispatcher) { database.block() } }

    /** Deletes files no record refers to. Only safe while holding the write lock. */
    fun removeUnreferencedFiles() =
        files.retainOnly(database.documentQueries.selectFileIds().executeAsList().toSet())
}
