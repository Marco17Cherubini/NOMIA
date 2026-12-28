package nomia.data

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.Dispatchers
import nomia.data.db.NomiaDatabase
import nomia.security.EncryptedFileStore
import nomia.security.SecretKey
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.sqlite.mc.SQLiteMCSqlCipherConfig
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.deleteRecursively

/** An isolated installation with its own directory and device key. Reopening it models an application restart. */
class TestInstallation : AutoCloseable {
    val directory: Path = Files.createTempDirectory("nomia-test")
    val database: Path = directory.resolve("nomia.db")
    val files: Path = directory.resolve("files")
    val key = SecretKey.random()

    fun open(key: SecretKey = this.key): NomiaStore =
        NomiaStore(driver(key), EncryptedFileStore(FileSystem.SYSTEM, files.toOkioPath()), Dispatchers.IO)

    fun driver(key: SecretKey = this.key): SqlDriver {
        val properties = SQLiteMCSqlCipherConfig.getV4Defaults().withRawUnsaltedKey(
            key.toByteArray(),
        ).build().toProperties()
        properties["foreign_keys"] = "true"
        properties["journal_mode"] = "WAL"
        return JdbcSqliteDriver("jdbc:sqlite:$database", properties, NomiaDatabase.Schema)
    }

    fun storedFiles(): List<Path> = Files.walk(directory).use { paths -> paths.filter(Files::isRegularFile).toList() }

    override fun close() {
        @OptIn(kotlin.io.path.ExperimentalPathApi::class)
        directory.deleteRecursively()
    }
}

fun withInstallation(block: suspend (TestInstallation) -> Unit) =
    TestInstallation().use { kotlinx.coroutines.runBlocking { block(it) } }

val SYNTHETIC_PDF = "%PDF-1.7 synthetic identity document".encodeToByteArray()
