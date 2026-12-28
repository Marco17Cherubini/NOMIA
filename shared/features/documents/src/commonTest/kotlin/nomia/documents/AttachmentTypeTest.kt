package nomia.documents

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AttachmentTypeTest {
    @Test
    fun typeIsRecognizedFromContent() {
        assertEquals(AttachmentType.PDF, attachmentTypeOf("%PDF-1.7 synthetic".encodeToByteArray()))
        assertEquals(AttachmentType.JPEG, attachmentTypeOf(byteArrayOf(-1, -40, -1, -32)))
        assertEquals(AttachmentType.PNG, attachmentTypeOf(byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10, 0)))
    }

    @Test
    fun otherContentIsNotAccepted() {
        for (content in listOf("", "%PDF", "<html>", "MZ")) assertNull(attachmentTypeOf(content.encodeToByteArray()))
    }
}
