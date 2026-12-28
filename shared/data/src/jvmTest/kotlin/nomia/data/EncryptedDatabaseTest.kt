package nomia.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.datetime.LocalDate
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.food.GroceryPurchase
import nomia.food.PurchaseItem
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity
import nomia.security.SecretKey
import java.sql.DriverManager
import java.sql.SQLException
import kotlin.io.path.name
import kotlin.io.path.readBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EncryptedDatabaseTest {
    private val marker = "SYNTHETIC-MARKER"

    private val purchase =
        Currency("DKK").let { dkk ->
            val item =
                PurchaseItem(Id.random(), marker, Quantity.of(1, MeasurementUnit.PIECE), Money(1_000, dkk))
            GroceryPurchase(Id.random(), LocalDate(2026, 12, 1), dkk, listOf(item))
        }

    @Test
    fun noFileContainsReadableDataWhileTheDatabaseIsInUse() =
        withInstallation { installation ->
            val store = installation.open()
            // An open read connection keeps the write-ahead log on disk, so that it is inspected as well.
            val observer = installation.driver()
            observer.newTransaction()
            observer.executeQuery(null, "SELECT count(*) FROM grocery_purchase", { it.next() }, 0)
            store.groceries.register(purchase)
            val document = store.documents.add(marker)
            store.documents.attach(document.id, "%PDF-$marker".encodeToByteArray())

            val files = installation.storedFiles()
            assertTrue(files.any { it.name == "nomia.db-wal" && it.readBytes().isNotEmpty() })
            assertTrue(files.any { it.parent == installation.files })
            for (file in files) {
                val content = file.readBytes().toString(Charsets.ISO_8859_1)
                assertFalse(marker in content, "${file.name} contains readable data")
                assertFalse("SQLite format 3" in content, "${file.name} is not encrypted")
                assertFalse("grocery_purchase" in content, "${file.name} exposes the schema")
            }
        }

    @Test
    fun dataSurvivesReopeningWithTheSameKey() =
        withInstallation { installation ->
            installation.open().groceries.register(purchase)

            assertEquals(purchase, installation.open().groceries.find(purchase.id))
        }

    @Test
    fun wrongOrMissingKeyIsRejectedAndLeavesTheDatabaseIntact() =
        withInstallation { installation ->
            installation.open().groceries.register(purchase)

            assertFailsWith<SQLException> { installation.open(SecretKey.random()) }
            assertFailsWith<SQLException> {
                DriverManager.getConnection("jdbc:sqlite:${installation.database}").use {
                    it.createStatement().executeQuery("SELECT * FROM grocery_purchase")
                }
            }
            assertEquals(purchase, installation.open().groceries.find(purchase.id))
        }

    @Test
    fun foreignKeysAreEnforced() =
        withInstallation { installation ->
            val driver = installation.driver() as JdbcSqliteDriver
            assertFailsWith<SQLException> {
                driver.execute(
                    null,
                    "INSERT INTO document_attachment VALUES ('missing', 'f', zeroblob(32), 'PDF', 1)",
                    0,
                )
            }
        }
}
