package nomia.security

import nomia.security.EncryptedFileStoreTest.Names.FIRST
import nomia.security.EncryptedFileStoreTest.Names.SECOND
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class EncryptedFileStoreTest {
    private object Names {
        const val FIRST = "0f8fad5b-d9cb-469f-a165-70867728950e"
        const val SECOND = "7c9e6679-7425-40de-944b-e07fc1f90ae7"
    }

    private val fileSystem = FakeFileSystem()
    private val directory = "/files".toPath()
    private val store = EncryptedFileStore(fileSystem, directory)
    private val key = SecretKey.random()
    private val content = "synthetic document".encodeToByteArray()

    @Test
    fun contentIsEncryptedOnDiskAndReadable() {
        store.write(FIRST, key, content)

        assertContentEquals(content, store.read(FIRST, key))
        assertEquals(listOf(directory / FIRST), fileSystem.list(directory))
        assertFalse("synthetic" in fileSystem.read(directory / FIRST) { readUtf8() })
    }

    @Test
    fun swappedFilesAreRejected() {
        store.write(FIRST, key, content)
        fileSystem.copy(directory / FIRST, directory / SECOND)

        assertFailsWith<DecryptionFailedException> { store.read(SECOND, key) }
    }

    @Test
    fun leftoversAreRemoved() {
        store.write(FIRST, key, content)
        store.write(SECOND, key, content)
        fileSystem.write(directory / "$FIRST.tmp") { writeUtf8("interrupted") }

        store.retainOnly(setOf(FIRST))

        assertEquals(listOf(directory / FIRST), fileSystem.list(directory))
    }

    @Test
    fun namesCannotLeaveTheDirectory() {
        for (name in listOf("", "../secret", "/etc/passwd", "a/b")) {
            assertFailsWith<IllegalArgumentException> { store.write(name, key, content) }
        }
    }
}
