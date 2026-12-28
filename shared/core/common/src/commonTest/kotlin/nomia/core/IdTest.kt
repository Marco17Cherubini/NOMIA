package nomia.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class IdTest {
    @Test
    fun randomIdentifiersRoundTrip() {
        val id = Id.random()

        assertEquals(id, Id.parse(id.value))
    }

    @Test
    fun nonCanonicalTextIsRejected() {
        val upperCase = "0F8FAD5B-D9CB-469F-A165-70867728950E"
        for (text in listOf("", "../../etc/passwd", "abc", upperCase)) {
            assertFailsWith<IllegalArgumentException> { Id.parse(text) }
        }
    }
}
