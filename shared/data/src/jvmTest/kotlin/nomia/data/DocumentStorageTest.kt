package nomia.data

import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DocumentStorageTest {
    @Test
    fun attachmentIsAvailableAfterRestartAndRemovable() =
        withInstallation { installation ->
            val id = installation.open().documents.run { add(" ID Card ").also { attach(it.id, SYNTHETIC_PDF) }.id }

            val store = installation.open()
            assertContentEquals(SYNTHETIC_PDF, store.documents.openAttachment(id))
            assertEquals(SYNTHETIC_PDF.size.toLong(), store.documents.list().single().attachment?.sizeInBytes)

            store.documents.removeAttachment(id)
            assertNull(store.documents.openAttachment(id))
            assertEquals("ID Card", store.documents.list().single().name)
            assertEquals(emptyList(), installation.files.listDirectoryEntries())
        }

    @Test
    fun replacingAndDeletingLeaveNoOldFiles() =
        withInstallation { installation ->
            val documents = installation.open().documents
            val id = documents.add("Contract").id
            documents.attach(id, SYNTHETIC_PDF)
            documents.attach(id, SYNTHETIC_PDF + 1)

            assertEquals(1, installation.files.listDirectoryEntries().size)
            assertContentEquals(SYNTHETIC_PDF + 1, documents.openAttachment(id))

            documents.delete(id)
            assertEquals(emptyList(), installation.files.listDirectoryEntries())
        }

    @Test
    fun rejectedContentKeepsThePreviousAttachment() =
        withInstallation { installation ->
            val documents = installation.open().documents
            val id = documents.add("Contract").id
            documents.attach(id, SYNTHETIC_PDF)

            val tooLarge = SYNTHETIC_PDF.copyOf(MAX_ATTACHMENT_BYTES + 1)
            for (content in listOf("<script>".encodeToByteArray(), ByteArray(0), tooLarge)) {
                assertFailsWith<IllegalArgumentException> { documents.attach(id, content) }
            }

            assertContentEquals(SYNTHETIC_PDF, documents.openAttachment(id))
            assertEquals(1, installation.files.listDirectoryEntries().size)
        }

    @Test
    fun attachingToAnUnknownDocumentLeavesNoFile() =
        withInstallation { installation ->
            val documents = installation.open().documents

            assertFailsWith<java.sql.SQLException> { documents.attach(nomia.core.Id.random(), SYNTHETIC_PDF) }

            assertEquals(emptyList(), installation.files.listDirectoryEntries())
        }

    @Test
    fun tamperedFileIsNotOpened() =
        withInstallation { installation ->
            val documents = installation.open().documents
            val id = documents.add("Contract").id
            documents.attach(id, SYNTHETIC_PDF)
            val file = installation.files.listDirectoryEntries().single()
            file.writeBytes(file.readBytes().also { it[20] = (it[20] + 1).toByte() })

            assertFailsWith<nomia.security.DecryptionFailedException> { documents.openAttachment(id) }
        }

    @Test
    fun leftoversOfAnInterruptedOperationAreRemovedAtStart() =
        withInstallation { installation ->
            val store = installation.open()
            val id = store.documents.add("Contract").id
            store.documents.attach(id, SYNTHETIC_PDF)
            installation.files.resolve("leftover.tmp").writeText("interrupted")

            installation.open().removeLeftoverFiles()

            assertEquals(1, installation.files.listDirectoryEntries().size)
            assertContentEquals(SYNTHETIC_PDF, store.documents.openAttachment(id))
        }
}
