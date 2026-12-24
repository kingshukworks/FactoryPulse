package app.rork.s243685zipvgq3o24cize.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.rork.s243685zipvgq3o24cize.Config
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_ENGLISH
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_KEYS
import app.rork.s243685zipvgq3o24cize.data.Department
import app.rork.s243685zipvgq3o24cize.data.Factory
import app.rork.s243685zipvgq3o24cize.data.LocalStore
import app.rork.s243685zipvgq3o24cize.data.Lot
import app.rork.s243685zipvgq3o24cize.data.Profile
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.data.ProductionItem
import app.rork.s243685zipvgq3o24cize.data.Repository
import app.rork.s243685zipvgq3o24cize.data.Session
import app.rork.s243685zipvgq3o24cize.data.SupabaseApi
import app.rork.s243685zipvgq3o24cize.util.CsvExporter
import app.rork.s243685zipvgq3o24cize.util.PdfExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class UiState(
    val ready: Boolean = false,
    val session: Session? = null,
    val profile: Profile? = null,
    val factory: Factory? = null,
    val departments: List<Department> = emptyList(),
    val entries: List<ProductionEntry> = emptyList(),
    val lots: List<Lot> = emptyList(),
    val items: List<ProductionItem> = emptyList(),
    val team: List<Profile> = emptyList(),
    val pendingIds: Set<String> = emptySet(),
    val pendingLotIds: Set<String> = emptySet(),
    val pendingItemIds: Set<String> = emptySet(),
    val language: String = "en",
) {
    val hasDemoData: Boolean get() = entries.any { it.isDemo } || departments.any { it.isDemo }
    val isOwner: Boolean get() = profile?.isOwner == true
    val isManager: Boolean get() = profile?.isManager == true

    /** The creating supervisor or a manager can edit an entry while it is open. */
    fun canEditEntry(entry: ProductionEntry): Boolean =
        entry.isOpen && ((entry.createdBy != null && entry.createdBy == session?.userId) || isManager)

    fun canFinalizeEntry(entry: ProductionEntry): Boolean = canEditEntry(entry)

    /** Only the owner or an admin can reopen a finalized shift. */
    fun canReopenEntry(entry: ProductionEntry): Boolean = !entry.isOpen && isManager

    /** Creators may remove their own open entry; owners and admins may remove any. */
    fun canDeleteEntry(entry: ProductionEntry): Boolean =
        isManager || (entry.isOpen && entry.createdBy == session?.userId)

    fun canManage(profile: Profile): Boolean =
        isOwner || (profile.role == "supervisor" && isManager)

    /** The department an entry belongs to (null when it was removed). */
    fun departmentFor(entry: ProductionEntry): Department? =
        departments.firstOrNull { it.id == entry.departmentId }

    fun isHotPressEntry(entry: ProductionEntry): Boolean = departmentFor(entry)?.isHotPress == true

    fun lotsFor(entry: ProductionEntry): List<Lot> =
        lots.filter { it.entryId == entry.id }
            .sortedWith(compareBy<Lot> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** End-of-day production sheet rows for an entry, in Sl. no order. */
    fun itemsFor(entry: ProductionEntry): List<ProductionItem> =
        items.filter { it.entryId == entry.id }
            .sortedWith(compareBy<ProductionItem> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** Departments this user may log entries for (supervisors can be bound to one). */
    val allowedDepartments: List<Department>
        get() {
            val assigned = profile?.takeIf { it.role == "supervisor" }?.departmentId
            return if (assigned == null) departments else departments.filter { it.id == assigned }
        }
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val store = LocalStore(app)
    private val repo = Repository(
        store,
        SupabaseApi(Config.EXPO_PUBLIC_SUPABASE_URL, Config.EXPO_PUBLIC_SUPABASE_ANON_KEY),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        val session = repo.restoreSession()
        _state.update {
            it.copy(session = session, language = repo.data.language, ready = true)
        }
        if (session != null) refresh()
        // Live sync: while the app is open, pull everyone's changes every few seconds.
        viewModelScope.launch {
            while (isActive) {
                delay(4_000)
                if (repo.data.session != null) refresh()
            }
        }
    }

    fun refresh() = viewModelScope.launch {
        try {
            repo.refresh()
        } catch (_: Exception) {
            // Offline: the cached data stays on screen.
        }
        publish()
    }

    private fun publish() {
        val d = repo.data
        _state.update {
            it.copy(
                session = d.session,
                profile = d.profile,
                factory = d.factory,
                departments = d.departments,
                entries = d.entries,
                lots = d.lots,
                items = d.items,
                team = d.team,
                pendingIds = d.pending.map { p -> p.clientId }.toSet(),
                pendingLotIds = d.pendingLots.map { l -> l.clientId }.toSet(),
                pendingItemIds = d.pendingItems.map { i -> i.clientId }.toSet(),
                language = d.language,
            )
        }
    }

    fun signIn(email: String, password: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.signIn(email, password)
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message?.ifBlank { null } ?: "Error")
        }
    }

    fun signUp(
        fullName: String,
        role: String,
        factoryName: String?,
        factoryCode: String?,
        email: String,
        password: String,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.signUp(fullName, role, factoryName, factoryCode, email, password)
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message?.ifBlank { null } ?: "Error")
        }
    }

    fun sendResetCode(email: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.sendResetCode(email)
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message?.ifBlank { null } ?: "Error")
        }
    }

    fun verifyResetCode(email: String, code: String, newPassword: String, onResult: (String?) -> Unit) =
        viewModelScope.launch {
            try {
                repo.verifyResetCode(email, code, newPassword)
                publish()
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message?.ifBlank { null } ?: "Error")
            }
        }

    /** Create a new shift plan (target first); lots are logged from the entry screen. */
    fun saveEntry(
        departmentId: String,
        entryDate: String,
        targetQty: Int,
        downtimeMinutes: Int,
        notes: String?,
        onResult: (String?, Boolean, String?) -> Unit,
    ) = viewModelScope.launch {
        var clientId: String? = null
        var err: String? = null
        try {
            clientId = repo.saveEntry(departmentId, entryDate, targetQty, downtimeMinutes, notes).clientId
        } catch (e: Exception) {
            err = e.message?.ifBlank { null } ?: "Error"
        }
        publish()
        onResult(err, repo.data.pending.isNotEmpty(), clientId)
    }

    fun updateEntryPlan(
        entryClientId: String,
        targetQty: Int,
        downtimeMinutes: Int,
        notes: String?,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateEntryPlan(entryClientId, targetQty, downtimeMinutes, notes)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun setEntryFinalized(entryClientId: String, finalized: Boolean, onResult: (String?) -> Unit) =
        viewModelScope.launch {
            try {
                repo.setEntryFinalized(entryClientId, finalized)
            } catch (e: Exception) {
                onResult(e.message ?: "Error")
                return@launch
            }
            publish()
            onResult(null)
        }

    fun deleteEntry(entryClientId: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.deleteEntry(entryClientId)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun saveConsumables(entryClientId: String, consumables: Map<String, String>, onResult: (String?) -> Unit) =
        viewModelScope.launch {
            try {
                repo.saveConsumables(entryClientId, consumables)
                publish()
                onResult(null)
            } catch (e: Exception) {
                onResult(e.message?.ifBlank { null } ?: "Error")
            }
        }

    fun addLot(
        entryClientId: String,
        lotNumber: String,
        totalQty: Int,
        rejectedQty: Int,
        rejectionReason: String?,
        sizeLength: Double? = null,
        sizeWidth: Double? = null,
        thicknessMm: Int? = null,
        ply: String? = null,
        pressure: String? = null,
        temperature: String? = null,
        inTime: String? = null,
        outTime: String? = null,
        productName: String? = null,
        glueLine: String? = null,
        naValue: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addLot(
                entryClientId, lotNumber, totalQty, rejectedQty, rejectionReason,
                sizeLength, sizeWidth, thicknessMm, ply, pressure, temperature,
                inTime, outTime, productName, glueLine, naValue,
            )
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun updateLot(
        lotClientId: String,
        lotNumber: String,
        totalQty: Int,
        rejectedQty: Int,
        rejectionReason: String?,
        sizeLength: Double? = null,
        sizeWidth: Double? = null,
        thicknessMm: Int? = null,
        ply: String? = null,
        pressure: String? = null,
        temperature: String? = null,
        inTime: String? = null,
        outTime: String? = null,
        productName: String? = null,
        glueLine: String? = null,
        naValue: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateLot(
                lotClientId, lotNumber, totalQty, rejectedQty, rejectionReason,
                sizeLength, sizeWidth, thicknessMm, ply, pressure, temperature,
                inTime, outTime, productName, glueLine, naValue,
            )
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteLot(lotClientId: String) = viewModelScope.launch {
        try {
            repo.deleteLot(lotClientId)
        } catch (_: Exception) {
        }
        publish()
    }

    /** End-of-day production sheet row (Hot Press). */
    fun addItem(
        entryClientId: String,
        sizeLength: Double?,
        sizeWidth: Double?,
        thicknessMm: Int?,
        pcs: Int,
        rejectedPcs: Int,
        glueLine: String?,
        naValue: String?,
        productName: String?,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addItem(entryClientId, sizeLength, sizeWidth, thicknessMm, pcs, rejectedPcs, glueLine, naValue, productName)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun updateItem(
        itemClientId: String,
        sizeLength: Double?,
        sizeWidth: Double?,
        thicknessMm: Int?,
        pcs: Int,
        rejectedPcs: Int,
        glueLine: String?,
        naValue: String?,
        productName: String?,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateItem(itemClientId, sizeLength, sizeWidth, thicknessMm, pcs, rejectedPcs, glueLine, naValue, productName)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteItem(itemClientId: String) = viewModelScope.launch {
        try {
            repo.deleteItem(itemClientId)
        } catch (_: Exception) {
        }
        publish()
    }

    fun removeTeamMember(profileId: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.removeTeamMember(profileId)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun updateTeamMember(profileId: String, role: String?, departmentId: String?, onResult: (String?) -> Unit) =
        viewModelScope.launch {
            try {
                repo.updateTeamMember(profileId, role, departmentId)
            } catch (e: Exception) {
                onResult(e.message ?: "Error")
                return@launch
            }
            publish()
            onResult(null)
        }

    /** Owner creates a supervisor account (name, email, temporary password, department). */
    fun createSupervisor(
        fullName: String,
        email: String,
        password: String,
        departmentId: String?,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.createSupervisor(fullName, email, password, departmentId)
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message?.ifBlank { null } ?: "Error")
        }
    }

    fun addDepartment(name: String, isHotPress: Boolean = false, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.addDepartment(name, if (isHotPress) "hot_press" else "standard")
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
        }
    }

    fun deleteDepartment(id: String) = viewModelScope.launch {
        try {
            repo.deleteDepartment(id)
        } catch (_: Exception) {
        }
        publish()
    }

    fun clearDemoData(onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.clearDemoData()
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
        }
    }

    fun setLanguage(lang: String) {
        repo.updateLanguage(lang)
        publish()
    }

    /** Entries within the report filter (department + date range). */
    fun filteredEntries(departmentId: String?, from: String?, to: String?): List<ProductionEntry> =
        repo.data.entries.filter { e ->
            (departmentId == null || e.departmentId == departmentId) &&
                (from == null || e.entryDate >= from) &&
                (to == null || e.entryDate <= to)
        }

    private fun reportRows(entries: List<ProductionEntry>): List<List<String>> {
        val names = repo.data.departments.associate { it.id to it.name }
        return entries.sortedWith(
            compareByDescending<ProductionEntry> { it.entryDate }.thenByDescending { it.createdAt ?: "" }
        ).map { e ->
            listOf(
                e.entryDate,
                names[e.departmentId] ?: "",
                if (e.isOpen) "Open" else "Finalized",
                e.targetQty.toString(),
                e.producedQty.toString(),
                e.rejectedQty.toString(),
                e.goodQty.toString(),
                e.downtimeMinutes.toString(),
                e.pendingQty.toString(),
                "${e.efficiency}%",
                e.notes ?: "",
            )
        }
    }

    fun csvString(entries: List<ProductionEntry>): String {
        val names = repo.data.departments.associate { it.id to it.name }
        val lotCounts = repo.data.lots.groupingBy { it.entryId }.eachCount()
        val sorted = entries.sortedWith(
            compareByDescending<ProductionEntry> { it.entryDate }.thenByDescending { it.createdAt ?: "" }
        )
        return CsvExporter.buildCsv(sorted, names, lotCounts, repo.data.lots, repo.data.items)
    }

    fun writeCsvTo(uri: Uri, entries: List<ProductionEntry>): Boolean = try {
        getApplication<Application>().contentResolver.openOutputStream(uri)?.use { os ->
            os.write(csvString(entries).toByteArray(Charsets.UTF_8))
        }
        true
    } catch (_: Exception) {
        false
    }

    fun shareCsv(entries: List<ProductionEntry>): Uri? = try {
        CsvExporter.writeToCache(getApplication(), csvString(entries))
    } catch (_: Exception) {
        null
    }

    fun sharePdf(entries: List<ProductionEntry>, subtitle: String): Uri? = try {
        PdfExporter.writeToCache(
            context = getApplication(),
            title = repo.data.factory?.name ?: "FactoryPulse",
            subtitle = subtitle,
            blocks = reportBlocks(entries),
        )
    } catch (_: Exception) {
        null
    }

    private fun fmtD(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else String.format("%.2f", v)

    /** PDF blocks: the standard summary table plus a Hot Press sheet per Hot Press entry. */
    private fun reportBlocks(entries: List<ProductionEntry>): List<PdfExporter.Block> {
        val names = repo.data.departments.associate { it.id to it.name }
        val sorted = entries.sortedWith(
            compareByDescending<ProductionEntry> { it.entryDate }.thenByDescending { it.createdAt ?: "" }
        )
        val standard = sorted.filter { !_state.value.isHotPressEntry(it) }
        val hotPress = sorted.filter { _state.value.isHotPressEntry(it) }
        val blocks = mutableListOf<PdfExporter.Block>()
        if (standard.isNotEmpty()) {
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Date", "Department", "Status", "Tgt", "Prod", "Rej", "Good", "Down", "Pend", "Eff"),
                    widths = floatArrayOf(64f, 104f, 58f, 42f, 56f, 52f, 42f, 46f, 46f, 35f),
                    rows = reportRows(standard),
                )
            )
        }
        for (e in hotPress) {
            val dept = names[e.departmentId] ?: ""
            blocks.add(PdfExporter.Block.Heading("HOT PRESS PRODUCTION CHART - $dept / ${e.entryDate}"))
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Item", "Qty"),
                    widths = floatArrayOf(300f, 200f),
                    rows = CONSUMABLE_KEYS.map { key ->
                        listOf(CONSUMABLE_ENGLISH[key] ?: key, e.consumables[key] ?: "")
                    },
                )
            )
            blocks.add(PdfExporter.Block.Heading("HOT PRESS PRODUCTION - $dept / ${e.entryDate}"))
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Sl. No", "Size", "Thickness", "Pcs", "Rej", "Sqft", "Glue Line", "N.A", "Product Name"),
                    widths = floatArrayOf(48f, 78f, 56f, 40f, 40f, 56f, 64f, 46f, 75f),
                    rows = _state.value.itemsFor(e).mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            if (item.sizeLength != null && item.sizeWidth != null) "${fmtD(item.sizeLength)} x ${fmtD(item.sizeWidth)} ft" else "",
                            item.thicknessMm?.let { "$it mm" } ?: "",
                            item.pcs.toString(),
                            item.rejectedPcs.toString(),
                            item.sqft?.let { fmtD(it) } ?: "",
                            item.glueLine ?: "",
                            item.naValue ?: "",
                            item.productName ?: "",
                        )
                    },
                )
            )
        }
        return blocks
    }

    fun signOut() {
        repo.signOut()
        publish()
    }
}
