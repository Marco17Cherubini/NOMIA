package nomia.data

import nomia.core.Id
import nomia.data.db.NomiaDatabase
import nomia.documents.AttachmentInfo
import nomia.documents.AttachmentType
import nomia.documents.Document
import nomia.documents.DocumentRepository
import nomia.documents.attachmentTypeOf
import nomia.security.SecretKey

/** Large enough for scanned documents, small enough to be processed in memory. */
internal const val MAX_ATTACHMENT_BYTES = 25 * 1024 * 1024

internal class SqlDocumentRepository(private val storage: Storage) : DocumentRepository {
    override suspend fun add(name: String): Document {
        val document = Document(Id.random(), name.trim(), attachment = null)
        storage.write { documentQueries.insertDocument(document.id.value, document.name) }
        return document
    }

    override suspend fun list(): List<Document> = storage.read { storedDocuments() }

    override suspend fun attach(documentId: Id, content: ByteArray) =
        storage.write {
            // The new file is complete before the record changes, so a failure keeps the previous attachment.
            try {
                storeAttachment(documentId, storage.encryptToNewFile(content))
            } finally {
                storage.removeUnreferencedFiles()
            }
        }

    // Takes the write lock so that the file cannot be replaced between reading its record and its content.
    override suspend fun openAttachment(documentId: Id): ByteArray? =
        storage.write { readAttachment(storage, documentId) }

    override suspend fun removeAttachment(documentId: Id) =
        storage.write {
            documentQueries.deleteAttachment(documentId.value)
            storage.removeUnreferencedFiles()
        }

    override suspend fun delete(documentId: Id) =
        storage.write {
            documentQueries.deleteDocument(documentId.value)
            storage.removeUnreferencedFiles()
        }
}

internal class StoredFile(val id: Id, val key: SecretKey, val info: AttachmentInfo)

/** Validates and encrypts [content] into a file no record refers to yet. */
internal fun Storage.encryptToNewFile(content: ByteArray): StoredFile {
    require(content.size <= MAX_ATTACHMENT_BYTES) { "Attachment is too large" }
    val type = requireNotNull(attachmentTypeOf(content)) { "Attachment format is not supported" }
    val file = StoredFile(Id.random(), SecretKey.random(), AttachmentInfo(type, content.size.toLong()))
    files.write(file.id.value, file.key, content)
    return file
}

internal fun NomiaDatabase.storeAttachment(documentId: Id, file: StoredFile) {
    documentQueries.putAttachment(
        document_id = documentId.value,
        file_id = file.id.value,
        file_key = file.key.toByteArray(),
        type = file.info.type.name,
        size_bytes = file.info.sizeInBytes,
    )
}

internal fun NomiaDatabase.readAttachment(storage: Storage, documentId: Id): ByteArray? =
    documentQueries.selectAttachment(documentId.value).executeAsOneOrNull()?.let {
        storage.files.read(it.file_id, SecretKey(it.file_key))
    }

internal fun NomiaDatabase.storedDocuments(): List<Document> =
    documentQueries
        .selectDocuments { id, name, type, size ->
            val info = if (type != null && size != null) AttachmentInfo(AttachmentType.valueOf(type), size) else null
            Document(Id.parse(id), name, info)
        }.executeAsList()
