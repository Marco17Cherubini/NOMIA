package nomia.data

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import nomia.backup.BackupException
import nomia.core.Currency
import nomia.core.Id
import nomia.core.Money
import nomia.data.db.NomiaDatabase
import nomia.documents.Document
import nomia.food.GroceryPurchase
import nomia.food.PurchaseItem
import nomia.inventory.Batch
import nomia.inventory.MeasurementUnit
import nomia.inventory.Quantity
import nomia.workspace.Module
import nomia.workspace.ModuleKind
import nomia.workspace.Workspace

/*
 * The backup's own representation of the data. It is independent of the database schema, so an old backup stays
 * readable after migrations: raise SNAPSHOT_VERSION for incompatible changes and keep converting older versions.
 */
internal const val SNAPSHOT_VERSION = 1

@Serializable
internal class Snapshot(
    val version: Int,
    val modules: List<ModuleRecord>,
    val purchases: List<PurchaseRecord>,
    val batches: List<BatchRecord>,
    /** The attachments follow as separate backup records, in the order of this list. */
    val documents: List<DocumentRecord>,
)

@Serializable
internal class ModuleRecord(val id: String, val kind: String, val name: String)

@Serializable
internal class PurchaseRecord(
    val id: String,
    val purchasedOn: String,
    val currency: String,
    val items: List<ItemRecord>,
)

@Serializable
internal class ItemRecord(
    val id: String,
    val product: String,
    val quantityThousandths: Long,
    val unit: String,
    val priceMinor: Long,
    val expiresOn: String?,
)

@Serializable
internal class BatchRecord(
    val id: String,
    val product: String,
    val remainingThousandths: Long,
    val unit: String,
    val expiresOn: String?,
)

@Serializable
internal class DocumentRecord(val id: String, val name: String, val hasAttachment: Boolean)

/** A snapshot whose content satisfies the rules of the domain. */
internal class BackupContent(
    val workspace: Workspace,
    val purchases: List<GroceryPurchase>,
    val batches: List<Batch>,
    val documents: List<Document>,
    val documentsWithAttachment: List<Id>,
) {
    init {
        requireDistinct(purchases.map(GroceryPurchase::id))
        requireDistinct(purchases.flatMap { purchase -> purchase.items.map(PurchaseItem::id) })
        requireDistinct(batches.map(Batch::id))
        requireDistinct(documents.map(Document::id))
    }

    private fun requireDistinct(ids: List<Id>) = require(ids.distinct().size == ids.size) { "Duplicate identifier" }
}

internal fun NomiaDatabase.snapshot(): Snapshot =
    Snapshot(
        version = SNAPSHOT_VERSION,
        modules = storedWorkspace()?.modules.orEmpty().map { ModuleRecord(it.id.value, it.kind.name, it.name) },
        purchases =
            storedPurchases().map { purchase ->
                PurchaseRecord(
                    id = purchase.id.value,
                    purchasedOn = purchase.purchasedOn.toString(),
                    currency = purchase.currency.code,
                    items = purchase.items.map(::itemRecord),
                )
            },
        batches =
            groceryQueries.selectBatches(::batch).executeAsList().map {
                BatchRecord(
                    id = it.id.value,
                    product = it.productName,
                    remainingThousandths = it.remaining.thousandths,
                    unit = it.remaining.unit.name,
                    expiresOn = it.expiresOn?.toString(),
                )
            },
        documents = storedDocuments().map { DocumentRecord(it.id.value, it.name, it.attachment != null) },
    )

private fun itemRecord(item: PurchaseItem) =
    ItemRecord(
        id = item.id.value,
        product = item.productName,
        quantityThousandths = item.quantity.thousandths,
        unit = item.quantity.unit.name,
        priceMinor = item.price.minorUnits,
        expiresOn = item.expiresOn?.toString(),
    )

/** @throws IllegalArgumentException when the content is malformed or breaks a domain rule */
internal fun parseSnapshot(encoded: ByteArray): BackupContent {
    val json = Json.parseToJsonElement(encoded.decodeToString())
    // The version decides how to read the rest, so it is checked before decoding the full structure.
    val version = requireNotNull(json.jsonObject["version"]?.jsonPrimitive?.intOrNull) { "Missing version" }
    if (version > SNAPSHOT_VERSION) throw BackupException.UnsupportedVersion(version)
    val snapshot = Json.decodeFromJsonElement(Snapshot.serializer(), json)
    return BackupContent(
        workspace = Workspace(snapshot.modules.map { Module(Id.parse(it.id), ModuleKind.valueOf(it.kind), it.name) }),
        purchases = snapshot.purchases.map(PurchaseRecord::toPurchase),
        batches =
            snapshot.batches.map {
                val remaining = Quantity(it.remainingThousandths, MeasurementUnit.valueOf(it.unit))
                Batch(Id.parse(it.id), it.product, remaining, it.expiresOn?.let(LocalDate::parse))
            },
        documents = snapshot.documents.map { Document(Id.parse(it.id), it.name, attachment = null) },
        documentsWithAttachment = snapshot.documents.filter(DocumentRecord::hasAttachment).map { Id.parse(it.id) },
    )
}

private fun PurchaseRecord.toPurchase(): GroceryPurchase {
    val purchaseCurrency = Currency(currency)
    val purchaseItems =
        items.map {
            PurchaseItem(
                id = Id.parse(it.id),
                productName = it.product,
                quantity = Quantity(it.quantityThousandths, MeasurementUnit.valueOf(it.unit)),
                price = Money(it.priceMinor, purchaseCurrency),
                expiresOn = it.expiresOn?.let(LocalDate::parse),
            )
        }
    return GroceryPurchase(Id.parse(id), LocalDate.parse(purchasedOn), purchaseCurrency, purchaseItems)
}
