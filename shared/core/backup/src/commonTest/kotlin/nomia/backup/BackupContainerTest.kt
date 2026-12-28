package nomia.backup

import okio.Buffer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BackupContainerTest {
    private val code = RecoveryCode.generate()
    private val records = listOf("first synthetic record", "", "third").map(String::encodeToByteArray)

    private fun write(content: List<ByteArray> = records): ByteArray {
        val buffer = Buffer()
        BackupWriter(buffer, code).run {
            content.forEach(::write)
            finish()
        }
        return buffer.readByteArray()
    }

    private fun readAll(backup: ByteArray, code: RecoveryCode = this.code): List<ByteArray> =
        BackupReader(Buffer().write(backup), code).run { records.map { read() }.also { finish() } }

    /** Byte ranges of the length-prefixed records that follow the 42-byte header. */
    private fun recordRanges(backup: ByteArray): List<IntRange> {
        val ranges = mutableListOf<IntRange>()
        var start = 42
        while (start < backup.size) {
            val length = Buffer().write(backup, start, 4).readInt()
            ranges += start until start + 4 + length
            start += 4 + length
        }
        return ranges
    }

    @Test
    fun recordsRoundTripAndAreEncrypted() {
        val backup = write()

        readAll(backup).zip(records).forEach { (actual, expected) -> assertContentEquals(expected, actual) }
        assertFalse("synthetic" in backup.decodeToString())
        assertFalse(backup.contentEquals(write()))
    }

    @Test
    fun everyModifiedByteIsDetected() {
        val backup = write()
        for (index in backup.indices) {
            assertFailsWith<BackupException>("byte $index") {
                readAll(backup.copyOf().also { it[index] = (it[index] + 1).toByte() })
            }
        }
    }

    @Test
    fun everyTruncationIsDetected() {
        val backup = write()
        for (size in backup.indices) assertFailsWith<BackupException>("size $size") { readAll(backup.copyOf(size)) }
    }

    @Test
    fun appendedReorderedAndRemovedRecordsAreDetected() {
        val backup = write()
        val header = backup.copyOf(42)
        val (first, second, third, final) = recordRanges(backup).map { backup.sliceArray(it) }

        assertContentEquals(backup, header + first + second + third + final)
        for (manipulated in listOf(
            backup + 0,
            header + second + first + third + final,
            header + first + second + final,
        )) {
            assertFailsWith<BackupException.WrongCodeOrDamaged> { readAll(manipulated) }
        }
    }

    @Test
    fun recordsOfAnotherBackupAreRejected() {
        val backup = write()
        val other = write()

        assertFailsWith<BackupException.WrongCodeOrDamaged> { readAll(backup.copyOf(42) + other.drop(42)) }
    }

    @Test
    fun differentCodeIsRejected() {
        assertFailsWith<BackupException.WrongCodeOrDamaged> { readAll(write(), RecoveryCode.generate()) }
    }

    @Test
    fun otherFilesAndVersionsAreNamedPrecisely() {
        assertFailsWith<BackupException.NotABackup> { readAll("%PDF-1.7".encodeToByteArray()) }
        val newer = write().also { it[9] = 2 }
        assertEquals(2, assertFailsWith<BackupException.UnsupportedVersion> { readAll(newer) }.version)
    }

    @Test
    fun hugeDeclaredLengthIsRejectedBeforeReading() {
        val malicious = write().copyOf(42) + byteArrayOf(0x7F, -1, -1, -1)
        assertFailsWith<BackupException.WrongCodeOrDamaged> { readAll(malicious) }
    }
}
