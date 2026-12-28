package nomia.backup

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class RecoveryCodeTest {
    @Test
    fun typedCodeIsReadLeniently() {
        repeat(50) {
            val shown = RecoveryCode.generate().reveal()
            val typed = " " + shown.lowercase().replace('-', ' ').replace('0', 'o').replace('1', 'l') + "\n"

            assertEquals(shown, assertNotNull(RecoveryCode.parse(typed)).reveal())
        }
    }

    @Test
    fun codesHaveTheDocumentedShapeAndDiffer() {
        val shown = RecoveryCode.generate().reveal()

        assertEquals(List(7) { 4 }, shown.split("-").map(String::length))
        assertNotEquals(shown, RecoveryCode.generate().reveal())
    }

    @Test
    fun malformedCodesAreRejected() {
        val shown = RecoveryCode.generate().reveal()
        for (text in listOf("", shown.dropLast(1), shown + "0", shown.replaceRange(0, 1, "U"))) {
            assertNull(RecoveryCode.parse(text))
        }
    }

    @Test
    fun codeIsNotPrinted() {
        val code = RecoveryCode.generate()

        assertFalse(code.reveal() in code.toString())
    }
}
