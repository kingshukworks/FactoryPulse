package app.rork.s243685zipvgq3o24cize.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String,
)

@Serializable
data class LocalData(
    val session: Session? = null,
    val profile: Profile? = null,
    val factory: Factory? = null,
    val departments: List<Department> = emptyList(),
    val entries: List<ProductionEntry> = emptyList(),
    val lots: List<Lot> = emptyList(),
    val items: List<ProductionItem> = emptyList(),
    val batches: List<FinishingBatch> = emptyList(),
    val dispatches: List<Dispatch> = emptyList(),
    val pending: List<ProductionEntry> = emptyList(),
    val pendingLots: List<Lot> = emptyList(),
    val pendingLotDeletes: List<String> = emptyList(),
    val pendingItems: List<ProductionItem> = emptyList(),
    val pendingBatches: List<FinishingBatch> = emptyList(),
    val pendingBatchDeletes: List<String> = emptyList(),
    val pendingDispatches: List<Dispatch> = emptyList(),
    val pendingDispatchDeletes: List<String> = emptyList(),
    val pendingItemDeletes: List<String> = emptyList(),
    val pendingEntryDeletes: List<String> = emptyList(),
    val pendingProfileDeletes: List<String> = emptyList(),
    val products: List<Product> = emptyList(),
    val pendingProducts: List<Product> = emptyList(),
    val pendingProductDeletes: List<String> = emptyList(),
    val categories: List<ProductCategory> = emptyList(),
    val pendingCategories: List<ProductCategory> = emptyList(),
    val pendingCategoryDeletes: List<String> = emptyList(),
    val team: List<Profile> = emptyList(),
    val language: String = "en",
    /** When the last server sync round-trip succeeded on this phone. */
    val lastSyncAt: String? = null,
    /** Why pending rows could not be uploaded, shown on the Data status card. */
    val lastSyncError: String? = null,
    val demoSeeded: Boolean = false,
)

/**
 * Offline-first local persistence: everything the app shows lives here as a JSON
 * file, so entry, browsing and CSV export work without a network. A background
 * sync keeps it aligned with Supabase. `pending` / `pendingLots` hold the latest
 * local state of rows not yet confirmed on the server (new or edited); they are
 * pushed with an upsert keyed on client_id.
 */
class LocalStore(context: Context) {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val file = File(context.filesDir, "factorypulse_data.json")
    private val lock = Any()

    fun load(): LocalData = synchronized(lock) {
        try {
            if (file.exists()) json.decodeFromString(LocalData.serializer(), file.readText()) else LocalData()
        } catch (_: Exception) {
            LocalData()
        }
    }

    fun save(data: LocalData): Unit = synchronized(lock) {
        try {
            file.writeText(json.encodeToString(LocalData.serializer(), data))
        } catch (_: Exception) {
        }
    }
}
