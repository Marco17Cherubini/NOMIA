package nomia.data

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import nomia.backup.BackupException
import nomia.backup.BackupWriter
import nomia.backup.RecoveryCode
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.documents.Document
import nomia.food.GroceryPurchase
import nomia.food.PurchaseItem
import nomia.inventory.Batch
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace
import okio.Buffer
import kotlin.io.path.listDirectoryEntries
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

/** Acceptance scenario 13. */
class BackupRestoreTest {
    private val dkk = Currency("DKK")
    private val code = RecoveryCode.generate()

    private data class State(
        val workspace: Workspace,
        val purchase: GroceryPurchase?,
        val batches: List<Batch>,
        val documents: List<Document>,
        val attachments: List<List<Byte>?>,
        val spending: List<Money>,
    )

    private val purchase =
        GroceryPurchase(
            Id.random(),
            LocalDate(2026, 12, 5),
            dkk,
            listOf(
                PurchaseItem(
                    Id.random(),
                    "Milk",
                    Quantity.of(1_000, MeasurementUnit.MILLILITRE),
                    Money(1_295, dkk),
                    LocalDate(2026, 12, 12),
                ),
                PurchaseItem(Id.random(), "Bread", Quantity.of(1, MeasurementUnit.PIECE), Money(2_500, dkk)),
            ),
        )

    private suspend fun NomiaStore.state(): State {
        val documents = documents.list()
        return State(
            workspace.load(),
            groceries.find(purchase.id),
            groceries.batches(),
            documents,
            documents.map { this.documents.openAttachment(it.id)?.toList() },
            grocerySpending.receiptTotals(YearMonth(2026, 12)),
        )
    }

    private suspend fun NomiaStore.fill() {
        workspace.update { it.delete(it.modules.single { module -> module.kind == ModuleKind.HEALTH }.id) }
        groceries.register(purchase)
        groceries.consume(
            groceries.batches().first {
                it.productName == "Milk"
            }.id,
            Quantity.of(250, MeasurementUnit.MILLILITRE),
        )
        documents.attach(documents.add("ID Card").id, SYNTHETIC_PDF)
        documents.add("Paper contract, no copy")
    }

    private suspend fun NomiaStore.export(): ByteArray =
        Buffer().also { backup.export(it, code) }.readByteArray()

    private suspend fun NomiaStore.restore(content: ByteArray, code: RecoveryCode = this@BackupRestoreTest.code) =
        backup.restore(Buffer().write(content), code)

    @Test
    fun backupRestoresEverythingOnAnotherDevice() =
        withInstallation { original ->
            val source = original.open().apply { fill() }
            val exported = source.export()

            withInstallation { replacement ->
                assertFalse(original.key.toByteArray().contentEquals(replacement.key.toByteArray()))
                replacement.open().documents.run { attach(add("Replaced by the restore").id, SYNTHETIC_PDF + 1) }

                replacement.open().restore(exported)

                val restored = replacement.open()
                assertEquals(source.state(), restored.state())
                assertContentEquals(
                    SYNTHETIC_PDF,
                    restored.documents.openAttachment(restored.documents.list().first().id),
                )
                assertEquals(1, replacement.files.listDirectoryEntries().size)
                // The restored data is fully usable, not just readable.
                restored.groceries.delete(purchase.id)
                assertEquals(emptyList(), restored.state().spending)
            }
        }

    @Test
    fun unusableBackupsLeaveExistingDataUnchanged() =
        withInstallation { original ->
            val exported = original.open().apply { fill() }.export()
            withInstallation { target ->
                val store = target.open()
                store.documents.attach(store.documents.add("Existing").id, SYNTHETIC_PDF)
                val before = store.state()

                suspend fun assertRejected(content: ByteArray, code: RecoveryCode = this.code) {
                    assertFailsWith<BackupException> { store.restore(content, code) }
                    assertEquals(before, target.open().state())
                    assertEquals(1, target.files.listDirectoryEntries().size)
                }
                assertRejected(exported, RecoveryCode.generate())
                assertRejected(ByteArray(0))
                assertRejected(exported.copyOf().also { it[9] = 2 })
                for (position in listOf(50, exported.size / 2, exported.size - 1)) {
                    assertRejected(exported.copyOf().also { it[position] = (it[position] + 1).toByte() })
                    // Includes cuts after the attachment was already written to a new file.
                    assertRejected(exported.copyOf(position))
                }
            }
        }

    @Test
    fun authenticBackupWithInvalidContentIsRejected() =
        withInstallation { target ->
            val store = target.open()
            val before = store.state()
            val id = Id.random().value

            fun module(kind: ModuleKind) = """{"id":"${Id.random()}","kind":"$kind","name":"x"}"""

            fun snapshot(modules: List<String>, version: Int = 1, documents: String = "") =
                """{"version":$version,"modules":$modules,"purchases":[],"batches":[],"documents":[$documents]}"""

            val valid = (ModuleKind.entries - ModuleKind.CUSTOM).map(::module)
            val cases =
                mapOf(
                    "not JSON" to "{",
                    "not an object" to "[]",
                    "missing core module" to snapshot(valid.drop(1)),
                    "too many modules" to snapshot(valid + List(6) { module(ModuleKind.CUSTOM) }),
                    "unknown module kind" to snapshot(valid + """{"id":"$id","kind":"OTHER","name":"x"}"""),
                    "path as identifier" to
                        snapshot(valid, documents = """{"id":"../../x","name":"x","hasAttachment":false}"""),
                    "duplicate document" to
                        snapshot(
                            valid,
                            documents = List(2) {
                                """{"id":"$id","name":"x","hasAttachment":false}"""
                            }.joinToString(),
                        ),
                    "newer content version" to snapshot(valid, version = 2),
                )
            for ((name, json) in cases) {
                val content = Buffer()
                BackupWriter(content, code).run {
                    write(json.encodeToByteArray())
                    finish()
                }
                assertFailsWith<BackupException>(name) { store.restore(content.readByteArray()) }
                assertEquals(before, store.state(), name)
            }
        }
}
