package nomia.documents

import nomia.core.Id

data class Document(val id: Id, val name: String, val attachment: AttachmentInfo?) {
    init {
        require(name.isNotBlank()) { "Document name is required" }
    }
}

data class AttachmentInfo(val type: AttachmentType, val sizeInBytes: Long)

enum class AttachmentType { PDF, JPEG, PNG }

interface DocumentRepository {
    suspend fun add(name: String): Document

    suspend fun list(): List<Document>

    /** Encrypts and stores [content] as the document's only attachment, replacing any previous one. */
    suspend fun attach(documentId: Id, content: ByteArray)

    /** The decrypted attachment, or null when the document has none. */
    suspend fun openAttachment(documentId: Id): ByteArray?

    suspend fun removeAttachment(documentId: Id)

    suspend fun delete(documentId: Id)
}

/** Recognizes the supported formats from their content, not from a file name or a declared type. */
fun attachmentTypeOf(content: ByteArray): AttachmentType? =
    when {
        content.startsWith("%PDF-".encodeToByteArray()) -> AttachmentType.PDF
        content.startsWith(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())) -> AttachmentType.JPEG
        content.startsWith(PNG_SIGNATURE) -> AttachmentType.PNG
        else -> null
    }

private val PNG_SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
    size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
