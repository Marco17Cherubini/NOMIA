package nomia.android

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import nomia.data.NomiaStore
import nomia.data.openEncryptedDatabase
import nomia.security.EncryptedFileStore
import nomia.security.KeystoreDatabaseKeyStore
import nomia.security.SecretKey
import nomia.security.keyForDatabase
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Exercises the real SQLCipher library and the real Android Keystore, which the JVM tests cannot do. */
class EncryptedStorageTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = context.getDatabasePath(NAME)

    @BeforeTest
    @AfterTest
    fun removeTestDatabase() {
        context.deleteDatabase(NAME)
    }

    @Test
    fun dataSurvivesReopeningAndIsNotReadableInTheFile() {
        val key = SecretKey.random()
        withStore(key) { store ->
            store.workspace.update { workspace ->
                workspace.rename(workspace.modules.single { it.kind == ModuleKind.FOOD }.id, MARKER)
            }
        }

        val content = database.readBytes()
        assertFalse(content.decodeToString().contains(MARKER))
        assertFalse(content.decodeToString(0, 16).startsWith("SQLite format 3"))
        withStore(key) { store -> assertTrue(store.workspace.load().modules.any { it.name == MARKER }) }
    }

    @Test
    fun aWrongKeyFailsAndLeavesTheDatabaseUntouched() {
        val key = SecretKey.random()
        withStore(key) { it.workspace.load() }
        val before = database.readBytes()

        assertFailsWith<Exception> { withStore(SecretKey.random()) { it.workspace.load() } }

        assertContentEquals(before, database.readBytes())
        withStore(key) { assertEquals(Workspace.initial().modules.size, it.workspace.load().modules.size) }
    }

    @Test
    fun theKeystoreReturnsTheSameKeyToANewProcess() {
        val first = KeystoreDatabaseKeyStore(context).keyForDatabase(databaseExists = false)
        withStore(first) { it.workspace.load() }

        val second = KeystoreDatabaseKeyStore(context).keyForDatabase(databaseExists = true)
        withStore(second) { assertEquals(Workspace.initial().modules.size, it.workspace.load().modules.size) }
    }

    private fun withStore(key: SecretKey, action: suspend (NomiaStore) -> Unit) {
        val driver = openEncryptedDatabase(context, NAME, key)
        val files = EncryptedFileStore(FileSystem.SYSTEM, context.cacheDir.resolve("test-attachments").toOkioPath())
        try {
            runBlocking { action(NomiaStore(driver, files, Dispatchers.IO)) }
        } finally {
            driver.close()
        }
    }

    private companion object {
        const val NAME = "encrypted-storage-test.db"
        const val MARKER = "Synthetic marker"
    }
}
