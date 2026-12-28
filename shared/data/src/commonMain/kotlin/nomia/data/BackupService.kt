package nomia.data

import kotlinx.serialization.json.Json
import nomia.backup.BackupException
import nomia.backup.BackupReader
import nomia.backup.BackupWriter
import nomia.backup.RecoveryCode
import nomia.core.Id
import nomia.data.db.NomiaDatabase
import okio.BufferedSink
import okio.BufferedSource

/**
 * Exports all data to an encrypted backup and restores it on any device.
 *
 * Device keys never enter a backup: attachments are decrypted for the export and encrypted with new keys on restore.
 */
class BackupService internal constructor(private val storage: Storage) {
    suspend fun export(sink: BufferedSink, code: RecoveryCode) {
        // Loading first guarantees that the default modules exist.
        SqlWorkspaceRepository(storage).load()
        storage.write {
            val writer = BackupWriter(sink, code)
            val snapshot = transactionWithResult { snapshot() }
            writer.write(Json.encodeToString(snapshot).encodeToByteArray())
            for (document in snapshot.documents.filter(DocumentRecord::hasAttachment)) {
                writer.write(checkNotNull(readAttachment(storage, Id.parse(document.id))) { "Attachment is missing" })
            }
            writer.finish()
        }
    }

    /**
     * Replaces all current data with the backup.
     *
     * Everything is authenticated and validated first. The records are then replaced in one transaction, so any
     * failure or interruption leaves the current data unchanged.
     *
     * @throws BackupException when the backup cannot be used
     */
    suspend fun restore(source: BufferedSource, code: RecoveryCode) =
        storage.write {
            try {
                val reader = BackupReader(source, code)
                val content = validated { parseSnapshot(reader.read()) }
                val files =
                    content.documentsWithAttachment.associateWith { id ->
                        val attachment = reader.read()
                        validated { storage.encryptToNewFile(attachment) }
                    }
                reader.finish()
                transaction { replaceAll(content, files) }
            } finally {
                // After success these are the replaced files; after a failure, the ones just written.
                storage.removeUnreferencedFiles()
            }
        }

    /** Domain constructors enforce the rules, including the module limit; here their rejection means a bad backup. */
    private inline fun <T> validated(block: () -> T): T =
        try {
            block()
        } catch (_: IllegalArgumentException) {
            throw BackupException.InvalidContent()
        }

    private fun NomiaDatabase.replaceAll(content: BackupContent, files: Map<Id, StoredFile>) {
        groceryQueries.deleteAllPurchases()
        groceryQueries.deleteAllBatches()
        documentQueries.deleteAllDocuments()

        replaceWorkspace(content.workspace)
        content.purchases.forEach { insertPurchase(it) }
        content.batches.forEach { insertBatch(it) }
        content.documents.forEach { documentQueries.insertDocument(it.id.value, it.name) }
        files.forEach { (documentId, file) -> storeAttachment(documentId, file) }
    }
}
