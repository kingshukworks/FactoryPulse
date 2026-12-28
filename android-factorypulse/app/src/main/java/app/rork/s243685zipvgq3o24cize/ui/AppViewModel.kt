package app.rork.s243685zipvgq3o24cize.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import app.rork.s243685zipvgq3o24cize.Config
import app.rork.s243685zipvgq3o24cize.data.Dispatch
import app.rork.s243685zipvgq3o24cize.data.DispatchLine
import app.rork.s243685zipvgq3o24cize.data.ProcessLine
import app.rork.s243685zipvgq3o24cize.data.isPhoneInput
import app.rork.s243685zipvgq3o24cize.data.phoneDigits
import app.rork.s243685zipvgq3o24cize.data.phoneEmail
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_ENGLISH
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_KEYS
import app.rork.s243685zipvgq3o24cize.data.Department
import app.rork.s243685zipvgq3o24cize.data.FinalStockLine
import app.rork.s243685zipvgq3o24cize.data.Factory
import app.rork.s243685zipvgq3o24cize.data.FinishingBatch
import app.rork.s243685zipvgq3o24cize.data.LocalStore
import app.rork.s243685zipvgq3o24cize.data.StockLine
import app.rork.s243685zipvgq3o24cize.data.Lot
import app.rork.s243685zipvgq3o24cize.data.Profile
import app.rork.s243685zipvgq3o24cize.data.Product
import app.rork.s243685zipvgq3o24cize.data.ProductCategory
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
    val batches: List<FinishingBatch> = emptyList(),
    val dispatches: List<Dispatch> = emptyList(),
    val products: List<Product> = emptyList(),
    val categories: List<ProductCategory> = emptyList(),
    val team: List<Profile> = emptyList(),
    val pendingIds: Set<String> = emptySet(),
    val pendingLotIds: Set<String> = emptySet(),
    val pendingItemIds: Set<String> = emptySet(),
    val pendingBatchIds: Set<String> = emptySet(),
    val pendingDispatchIds: Set<String> = emptySet(),
    val pendingProductIds: Set<String> = emptySet(),
    val pendingCategoryIds: Set<String> = emptySet(),
    val lastSyncAt: String? = null,
    val lastSyncError: String? = null,
    val language: String = "en",
) {
    /** How many local changes are still waiting to reach the server. */
    val pendingSyncCount: Int
        get() = pendingIds.size + pendingLotIds.size + pendingItemIds.size +
            pendingBatchIds.size + pendingDispatchIds.size + pendingProductIds.size + pendingCategoryIds.size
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

    /** Product catalog grouped by category, in the factory's category order. */
    fun productCatalog(): List<Pair<String, List<Product>>> {
        val remaining = products.groupBy { it.category }.toMutableMap()
        val ordered = mutableListOf<Pair<String, List<Product>>>()
        categories.forEach { c -> remaining.remove(c.name)?.let { ordered.add(c.name to it.sortedBy { p -> p.name.lowercase() }) } }
        remaining.forEach { (cat, list) -> ordered.add(cat to list.sortedBy { p -> p.name.lowercase() }) }
        return ordered
    }

    fun lotsFor(entry: ProductionEntry): List<Lot> =
        lots.filter { it.entryId == entry.id }
            .sortedWith(compareBy<Lot> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** End-of-day production sheet rows for an entry, in Sl. no order. */
    fun itemsFor(entry: ProductionEntry): List<ProductionItem> =
        items.filter { it.entryId == entry.id }
            .sortedWith(compareBy<ProductionItem> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** Finishing pulls + check reports for an entry, in order. */
    fun batchesFor(entry: ProductionEntry): List<FinishingBatch> =
        batches.filter { it.entryId == entry.id }
            .sortedWith(compareBy<FinishingBatch> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** Dispatches recorded in this entry, in order. */
    fun dispatchesFor(entry: ProductionEntry): List<Dispatch> =
        dispatches.filter { it.entryId == entry.id }
            .sortedWith(compareBy<Dispatch> { it.createdAt ?: "9999" }.thenBy { it.clientId })

    /** Hot Press stock: produced pcs (end-of-day items) minus pcs pulled into Finishing. */
    fun hpStock(): List<StockLine> {
        val hpEntryIds = entries.filter { isHotPressEntry(it) }.map { it.id }.toSet()
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?, val d: String)
        val produced = mutableMapOf<Key, Int>()
        items.filter { it.entryId in hpEntryIds }.forEach { i ->
            val e = entries.firstOrNull { it.id == i.entryId } ?: return@forEach
            val key = Key(i.productName?.trim()?.lowercase() ?: "", i.thicknessMm, i.sizeLength, i.sizeWidth, e.entryDate)
            produced[key] = (produced[key] ?: 0) + i.pcs
        }
        val pulled = mutableMapOf<Key, Int>()
        batches.forEach { b ->
            val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth, b.productionDate ?: "")
            pulled[key] = (pulled[key] ?: 0) + b.qtyPulled
        }
        return produced.map { (k, producedPcs) ->
            StockLine(
                productName = k.p, thicknessMm = k.t, sizeLength = k.l, sizeWidth = k.w,
                productionDate = k.d, produced = producedPcs, pulled = pulled[k] ?: 0,
            )
        }.filter { it.available > 0 }
            .sortedWith(compareByDescending<StockLine> { it.productionDate }.thenBy { it.productName })
    }

    /**
     * Final inventory: ready finished goods per product / thickness / size,
     * net of what Dispatch already shipped. `ready` = Σ ready_dispatch − dispatched.
     */
    /** Batches produced on or before `asOf` (all batches when `asOf` is null). */
    private fun batchesAsOf(asOf: String?) =
        if (asOf == null) batches else batches.filter { it.productionDate != null && it.productionDate <= asOf }

    /** Dispatches recorded on or before `asOf` by entry date (all when `asOf` is null). */
    fun dispatchesAsOf(asOf: String?): List<Dispatch> {
        if (asOf == null) return dispatches
        val dateById = entries.associate { it.id to it.entryDate }
        return dispatches.filter { dateById[it.entryId]?.let { d -> d <= asOf } == true }
    }

    fun finalInventory(asOf: String? = null): List<FinalStockLine> {
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?)
        val ready = mutableMapOf<Key, Int>()
        val repairing = mutableMapOf<Key, Int>()
        batchesAsOf(asOf).forEach { b ->
            val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth)
            ready[key] = (ready[key] ?: 0) + (b.readyDispatch ?: 0)
            repairing[key] = (repairing[key] ?: 0) + (b.repairingB ?: 0)
        }
        val dispatched = mutableMapOf<Key, Int>()
        dispatchesAsOf(asOf).forEach { d ->
            val key = Key(d.productName.trim().lowercase(), d.thicknessMm, d.sizeLength, d.sizeWidth)
            dispatched[key] = (dispatched[key] ?: 0) + d.qty
        }
        val keys = (ready.keys + dispatched.keys).filter { (ready[it] ?: 0) > 0 || (dispatched[it] ?: 0) > 0 }
        return keys.map { k ->
            FinalStockLine(
                productName = k.p, thicknessMm = k.t, sizeLength = k.l, sizeWidth = k.w,
                ready = ((ready[k] ?: 0) - (dispatched[k] ?: 0)).coerceAtLeast(0),
                repairingB = repairing[k] ?: 0,
                dispatched = dispatched[k] ?: 0,
            )
        }.sortedBy { it.productName }
    }

    /** Pieces shipped out, per product / thickness / size. */
    fun dispatchedStock(asOf: String? = null): List<DispatchLine> {
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?)
        val totals = mutableMapOf<Key, Int>()
        dispatchesAsOf(asOf).forEach { d ->
            val key = Key(d.productName.trim().lowercase(), d.thicknessMm, d.sizeLength, d.sizeWidth)
            totals[key] = (totals[key] ?: 0) + d.qty
        }
        return totals.map { (k, q) ->
            DispatchLine(productName = k.p, thicknessMm = k.t, sizeLength = k.l, sizeWidth = k.w, qty = q)
        }.sortedBy { it.productName }
    }

    /** Ready (not yet dispatched) pieces for one lot number, across Finishing batches. */
    fun lotReady(lotNo: String): Int {
        val lot = lotNo.trim()
        if (lot.isEmpty()) return 0
        val readyForLot = batches.filter { it.lotNo?.trim()?.equals(lot, ignoreCase = true) == true }
            .sumOf { it.readyDispatch ?: 0 }
        val dispatchedForLot = dispatches.filter { it.lotNo.trim().equals(lot, ignoreCase = true) }
            .sumOf { it.qty }
        return (readyForLot - dispatchedForLot).coerceAtLeast(0)
    }

    /** Pieces in Finishing waiting for processing, per product / thickness / size. */
    fun processingStock(asOf: String? = null): List<ProcessLine> {
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?)
        val pending = mutableMapOf<Key, Int>()
        batchesAsOf(asOf).forEach { b ->
            // Pcs already marked Ready (or sent for repair) are no longer waiting
            // for processing and must not be pulled again.
            val q = ((b.pendingProcess ?: 0) - (b.readyDispatch ?: 0) - (b.repairingB ?: 0)).coerceAtLeast(0)
            if (q > 0) {
                val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth)
                pending[key] = (pending[key] ?: 0) + q
            }
        }
        batches.filter { it.pullSource == "pending" }.forEach { b ->
            val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth)
            pending[key] = ((pending[key] ?: 0) - b.qtyPulled).coerceAtLeast(0)
        }
        return pending.map { (k, q) ->
            ProcessLine(
                productName = k.p, thicknessMm = k.t, sizeLength = k.l, sizeWidth = k.w, pending = q,
            )
        }.sortedBy { it.productName }
    }

    /**
     * Pending-for-process pcs from earlier shifts, grouped per product / thickness /
     * size / production date — Finishing can pull these into the current shift.
     * Already-pulled pending pcs (this shift included) are subtracted.
     */
    fun pendingPullStock(excludeEntryClientId: String?): List<StockLine> {
        val excludeEntryId = excludeEntryClientId?.let { c -> entries.firstOrNull { it.clientId == c }?.id }
        data class Key(val p: String, val t: Int?, val l: Double?, val w: Double?, val d: String)
        val pending = mutableMapOf<Key, Int>()
        batches.forEach { b ->
            if (b.entryId == excludeEntryId) return@forEach
            // Pcs already marked Ready (or sent for repair) are no longer waiting
            // for processing and must not be pulled again.
            val q = ((b.pendingProcess ?: 0) - (b.readyDispatch ?: 0) - (b.repairingB ?: 0)).coerceAtLeast(0)
            if (q > 0) {
                val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth, b.productionDate ?: "")
                pending[key] = (pending[key] ?: 0) + q
            }
        }
        batches.filter { it.pullSource == "pending" }.forEach { b ->
            val key = Key(b.productName.trim().lowercase(), b.thicknessMm, b.sizeLength, b.sizeWidth, b.productionDate ?: "")
            pending[key] = ((pending[key] ?: 0) - b.qtyPulled).coerceAtLeast(0)
        }
        return pending.filter { (_, q) -> q > 0 }.map { (k, q) ->
            StockLine(
                productName = k.p, thicknessMm = k.t, sizeLength = k.l, sizeWidth = k.w,
                productionDate = k.d, produced = q, pulled = 0, fromPending = true,
            )
        }.sortedWith(compareByDescending<StockLine> { it.productionDate }.thenBy { it.productName })
    }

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
                batches = d.batches,
                dispatches = d.dispatches,
                products = d.products,
                categories = d.categories,
                team = d.team,
                pendingIds = d.pending.map { p -> p.clientId }.toSet(),
                pendingLotIds = d.pendingLots.map { l -> l.clientId }.toSet(),
                pendingItemIds = d.pendingItems.map { i -> i.clientId }.toSet(),
                pendingBatchIds = d.pendingBatches.map { b -> b.clientId }.toSet(),
                pendingDispatchIds = d.pendingDispatches.map { d -> d.clientId }.toSet(),
                pendingProductIds = d.pendingProducts.map { p -> p.clientId }.toSet(),
                pendingCategoryIds = d.pendingCategories.map { c -> c.clientId }.toSet(),
                lastSyncAt = d.lastSyncAt,
                lastSyncError = d.lastSyncError,
                language = d.language,
            )
        }
    }

    fun signIn(loginId: String, password: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            val email = if (isPhoneInput(loginId)) phoneEmail(phoneDigits(loginId)) else loginId.trim()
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
            val isPhone = isPhoneInput(email)
            val loginEmail = if (isPhone) phoneEmail(phoneDigits(email)) else email.trim()
            repo.signUp(fullName, role, factoryName, factoryCode, loginEmail, password, if (isPhone) phoneDigits(email) else null)
            publish()
            onResult(null)
        } catch (e: Exception) {
            onResult(e.message?.ifBlank { null } ?: "Error")
        }
    }

    /** Owner sets a member's password directly -- used for phone-number accounts. */
    fun resetMemberPassword(memberId: String, newPassword: String, onResult: (String?) -> Unit) =
        viewModelScope.launch {
            try {
                repo.setMemberPassword(memberId, newPassword)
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
        notes: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addLot(
                entryClientId, lotNumber, totalQty, rejectedQty, rejectionReason,
                sizeLength, sizeWidth, thicknessMm, ply, pressure, temperature,
                inTime, outTime, productName, glueLine, naValue, notes,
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
        notes: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateLot(
                lotClientId, lotNumber, totalQty, rejectedQty, rejectionReason,
                sizeLength, sizeWidth, thicknessMm, ply, pressure, temperature,
                inTime, outTime, productName, glueLine, naValue, notes,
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
        ply: String? = null,
        outTime: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addItem(entryClientId, sizeLength, sizeWidth, thicknessMm, pcs, rejectedPcs, glueLine, naValue, productName, ply, outTime)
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
        ply: String? = null,
        outTime: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateItem(itemClientId, sizeLength, sizeWidth, thicknessMm, pcs, rejectedPcs, glueLine, naValue, productName, ply, outTime)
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

    /** Pull qty pcs of Hot Press stock into this Finishing shift. */
    fun addBatch(
        entryClientId: String,
        sourceItemId: String?,
        productName: String,
        thicknessMm: Int?,
        sizeLength: Double?,
        sizeWidth: Double?,
        productionDate: String?,
        qtyPulled: Int,
        lotNo: String? = null,
        pullSource: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addBatch(entryClientId, sourceItemId, productName, thicknessMm, sizeLength, sizeWidth, productionDate, qtyPulled, lotNo, pullSource)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    /** First / final checking report values. */
    fun updateBatch(
        batchClientId: String,
        bocketPcs: Int?,
        checkThickness: String?,
        pendingProcess: Int?,
        readyDispatch: Int?,
        repairingB: Int?,
        lotNo: String? = null,
        notes: String? = null,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.updateBatch(batchClientId, bocketPcs, checkThickness, pendingProcess, readyDispatch, repairingB, lotNo, notes)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteBatch(batchClientId: String) = viewModelScope.launch {
        try {
            repo.deleteBatch(batchClientId)
        } catch (_: Exception) {
        }
        publish()
    }

    /** Record a dispatch against a finishing lot. */
    fun addDispatch(
        entryClientId: String,
        lotNo: String,
        qty: Int,
        consignee: String?,
        vehicleNo: String?,
        onResult: (String?) -> Unit,
    ) = viewModelScope.launch {
        try {
            repo.addDispatch(entryClientId, lotNo, qty, consignee, vehicleNo)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteDispatch(dispatchClientId: String) = viewModelScope.launch {
        try {
            repo.deleteDispatch(dispatchClientId)
        } catch (_: Exception) {
        }
        publish()
    }

    /** Add a product to the factory catalog (owner/admins). */
    fun addProduct(name: String, category: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.addProduct(name, category)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun updateProduct(p: Product, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.updateProduct(p)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    /** Category management (owner/admins). onResult gets an error key or null. */
    fun addCategory(name: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            repo.addCategory(name)
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun updateCategory(categoryClientId: String, newName: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            val err = repo.updateCategory(categoryClientId, newName)
            if (err != null) {
                onResult(err)
                return@launch
            }
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteCategory(categoryClientId: String, onResult: (String?) -> Unit) = viewModelScope.launch {
        try {
            val err = repo.deleteCategory(categoryClientId)
            if (err != null) {
                onResult(err)
                return@launch
            }
        } catch (e: Exception) {
            onResult(e.message ?: "Error")
            return@launch
        }
        publish()
        onResult(null)
    }

    fun deleteProduct(productClientId: String) = viewModelScope.launch {
        try {
            repo.deleteProduct(productClientId)
        } catch (_: Exception) {
        }
        publish()
    }

    /** Auto-create EOD rows from the entry's lots; onResult gets the count created. */
    private var generatingEod = false
    fun generateEodItems(entryClientId: String, onResult: (Int) -> Unit) = viewModelScope.launch {
        if (generatingEod) return@launch
        var count = 0
        generatingEod = true
        try {
            count = repo.generateEodItems(entryClientId)
        } catch (_: Exception) {
        }
        generatingEod = false
        publish()
        onResult(count)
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
        val base = CsvExporter.buildCsv(sorted, names, lotCounts, repo.data.lots, repo.data.items)
        val sb = StringBuilder(base)
        val finishing = sorted.filter { _state.value.departmentFor(it)?.isFinishing == true }
        if (finishing.isNotEmpty()) {
            sb.append("\r\n*FINISHING PROCESS*\r\n")
            sb.append("Date,Sl. No,Product,Thickness (mm),Size (ft),Pulled From Date,Pulled,Bocket (pcs),Thickness Check,Pending for Process,Ready for Dispatch,Repairing (B),Lot No,Notes\r\n")
            for (e in finishing) {
                val dept = names[e.departmentId] ?: ""
                _state.value.batchesFor(e).forEachIndexed { idx, b ->
                    val size = if (b.sizeLength != null && b.sizeWidth != null) "${fmtD(b.sizeLength)}x${fmtD(b.sizeWidth)}" else ""
                    sb.appendLine(
                        listOf(
                            e.entryDate, (idx + 1).toString(), b.productName,
                            b.thicknessMm?.toString() ?: "", size, b.productionDate ?: "",
                            b.qtyPulled.toString(),
                            b.bocketPcs?.toString() ?: "", b.checkThickness ?: "", b.pendingProcess?.toString() ?: "",
                            b.readyDispatch?.toString() ?: "", b.repairingB?.toString() ?: "",
                            b.lotNo ?: "", b.notes ?: "",
                        ).joinToString(",") { CsvExporter.escape(it) }
                    )
                }
            }
            val dispatchRows = sorted.flatMap { e -> _state.value.dispatchesFor(e) }
            if (dispatchRows.isNotEmpty()) {
                sb.append("\r\n*DISPATCHES*\r\n")
                sb.append("Date,Lot No,Product,Thickness (mm),Size (ft),Qty,Consignee,Vehicle No\r\n")
                for (d in dispatchRows) {
                    val size = if (d.sizeLength != null && d.sizeWidth != null) "${fmtD(d.sizeLength)}x${fmtD(d.sizeWidth)}" else ""
                    sb.appendLine(
                        listOf(
                            sorted.firstOrNull { it.id == d.entryId }?.entryDate ?: "",
                            d.lotNo, d.productName, d.thicknessMm?.toString() ?: "", size,
                            d.qty.toString(), d.consignee ?: "", d.vehicleNo ?: "",
                        ).joinToString(",") { CsvExporter.escape(it) }
                    )
                }
            }
            val inv = _state.value.finalInventory()
            if (inv.isNotEmpty()) {
                sb.append("\r\n*FINAL INVENTORY (READY FINISHED GOODS)*\r\n")
                sb.append("Product,Thickness (mm),Size (ft),Ready Qty,Repairing (B)\r\n")
                for (i in inv) {
                    val size = if (i.sizeLength != null && i.sizeWidth != null) "${fmtD(i.sizeLength)}x${fmtD(i.sizeWidth)}" else ""
                    sb.appendLine(
                        listOf(i.productName, i.thicknessMm?.toString() ?: "", size, i.ready.toString(), i.repairingB.toString())
                            .joinToString(",") { CsvExporter.escape(it) }
                    )
                }
            }
        }
        return sb.toString()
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
                    totals = listOf(
                        "Total", "", "",
                        standard.sumOf { it.targetQty }.toString(),
                        standard.sumOf { it.producedQty }.toString(),
                        standard.sumOf { it.rejectedQty }.toString(),
                        standard.sumOf { it.goodQty }.toString(),
                        standard.sumOf { it.downtimeMinutes }.toString(),
                        standard.sumOf { it.pendingQty }.toString(),
                        "",
                    ),
                )
            )
        }
        for (e in sorted.filter { _state.value.departmentFor(it)?.isFinishing == true }) {
            val dept = names[e.departmentId] ?: ""
            val eBatches = _state.value.batchesFor(e)
            if (eBatches.isNotEmpty()) {
                blocks.add(PdfExporter.Block.Heading("FINISHING PROCESS - $dept / ${e.entryDate}"))
                blocks.add(
                    PdfExporter.Block.Table(
                        headers = listOf("Sl", "Product", "Thk", "Size", "From", "Pulled", "Bocket", "Pending", "Ready", "Rep-B", "Lot No"),
                        widths = floatArrayOf(28f, 74f, 32f, 56f, 46f, 40f, 40f, 44f, 40f, 38f, 40f),
                        rows = eBatches.mapIndexed { idx, b ->
                            listOf(
                                (idx + 1).toString(),
                                b.productName,
                                b.thicknessMm?.toString() ?: "",
                                if (b.sizeLength != null && b.sizeWidth != null) "${fmtD(b.sizeLength)}x${fmtD(b.sizeWidth)}" else "",
                                b.productionDate ?: "",
                                b.qtyPulled.toString(),
                                b.bocketPcs?.toString() ?: "",
                                b.pendingProcess?.toString() ?: "",
                                b.readyDispatch?.toString() ?: "",
                                b.repairingB?.toString() ?: "",
                                b.lotNo ?: "",
                            )
                        },
                        totals = listOf(
                            "", "Total", "", "", "",
                            eBatches.sumOf { it.qtyPulled }.toString(),
                            eBatches.sumOf { it.bocketPcs ?: 0 }.toString(),
                            eBatches.sumOf { it.pendingProcess ?: 0 }.toString(),
                            eBatches.sumOf { it.readyDispatch ?: 0 }.toString(),
                            eBatches.sumOf { it.repairingB ?: 0 }.toString(),
                            "",
                        ),
                    )
                )
                val eDispatches = _state.value.dispatchesFor(e)
                if (eDispatches.isNotEmpty()) {
                    blocks.add(PdfExporter.Block.Heading("DISPATCHES - $dept / ${e.entryDate}"))
                    blocks.add(
                        PdfExporter.Block.Table(
                            headers = listOf("Sl", "Lot No", "Product", "Thk", "Size", "Qty", "Consignee", "Vehicle No"),
                            widths = floatArrayOf(28f, 56f, 78f, 32f, 56f, 36f, 92f, 66f),
                            rows = eDispatches.mapIndexed { idx, d ->
                                listOf(
                                    (idx + 1).toString(),
                                    d.lotNo,
                                    d.productName,
                                    d.thicknessMm?.toString() ?: "",
                                    if (d.sizeLength != null && d.sizeWidth != null) "${fmtD(d.sizeLength)}x${fmtD(d.sizeWidth)}" else "",
                                    d.qty.toString(),
                                    d.consignee ?: "",
                                    d.vehicleNo ?: "",
                                )
                            },
                        )
                    )
                }
            }
        }
        val inv = _state.value.finalInventory()
        if (inv.isNotEmpty()) {
            blocks.add(PdfExporter.Block.Heading("FINAL INVENTORY (READY FINISHED GOODS)"))
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Product", "Thk", "Size", "Ready", "Rep-B"),
                    widths = floatArrayOf(160f, 60f, 90f, 70f, 70f),
                    rows = inv.map { i ->
                        listOf(
                            i.productName,
                            i.thicknessMm?.toString() ?: "",
                            if (i.sizeLength != null && i.sizeWidth != null) "${fmtD(i.sizeLength)}x${fmtD(i.sizeWidth)}" else "",
                            i.ready.toString(),
                            i.repairingB.toString(),
                        )
                    },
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
            val eLots = _state.value.lotsFor(e)
            if (eLots.isNotEmpty()) {
                blocks.add(PdfExporter.Block.Heading("HOT PRESS LOTS - $dept / ${e.entryDate}"))
                blocks.add(
                    PdfExporter.Block.Table(
                        headers = listOf("Lot No", "Product", "Size", "Thk", "Ply", "Pressure", "Temp", "Sqft", "In", "Out"),
                        widths = floatArrayOf(48f, 72f, 56f, 34f, 32f, 52f, 46f, 48f, 42f, 42f),
                        rows = eLots.map { l ->
                            listOf(
                                l.lotNumber,
                                l.productName ?: "",
                                if (l.sizeLength != null && l.sizeWidth != null) "${fmtD(l.sizeLength)}x${fmtD(l.sizeWidth)}" else "",
                                l.thicknessMm?.toString() ?: "",
                                l.ply ?: "",
                                l.pressure ?: "",
                                l.temperature ?: "",
                                l.sqft?.let { fmtD(it) } ?: "",
                                l.inTime ?: "",
                                l.outTime ?: "",
                            )
                        },
                    )
                )
            }
            blocks.add(PdfExporter.Block.Heading("HOT PRESS PRODUCTION - $dept / ${e.entryDate}"))
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Sl. No", "Size", "Thk", "Ply", "Pcs", "Rej", "Sqft", "Glue Line", "N.A", "Out", "Product"),
                    widths = floatArrayOf(44f, 70f, 48f, 34f, 38f, 36f, 50f, 56f, 38f, 42f, 60f),
                    rows = _state.value.itemsFor(e).mapIndexed { idx, item ->
                        listOf(
                            (idx + 1).toString(),
                            if (item.sizeLength != null && item.sizeWidth != null) "${fmtD(item.sizeLength)} x ${fmtD(item.sizeWidth)} ft" else "",
                            item.thicknessMm?.let { "$it mm" } ?: "",
                            item.ply ?: "",
                            item.pcs.toString(),
                            item.rejectedPcs.toString(),
                            item.sqft?.let { fmtD(it) } ?: "",
                            item.glueLine ?: "",
                            item.naValue ?: "",
                            item.outTime ?: "",
                            item.productName ?: "",
                        )
                    },
                    totals = listOf(
                        "", "Total", "", "",
                        _state.value.itemsFor(e).sumOf { it.pcs }.toString(),
                        _state.value.itemsFor(e).sumOf { it.rejectedPcs }.toString(),
                        fmtD(_state.value.itemsFor(e).sumOf { it.sqft ?: 0.0 }),
                        _state.value.itemsFor(e).mapNotNull { it.glueLine?.toDoubleOrNull() }.sum().let { if (it == 0.0) "" else fmtD(it) },
                        _state.value.itemsFor(e).mapNotNull { it.naValue?.toDoubleOrNull() }.sum().let { if (it == 0.0) "" else fmtD(it) },
                        "", "", "",
                    ),
                )
            )
        }
        return blocks
    }

    /** Dated inventory report: dispatched / processing as of a calendar date. */
    fun shareInventoryPdf(asOf: String): Uri? = try {
        PdfExporter.writeToCache(
            context = getApplication(),
            title = repo.data.factory?.name ?: "FactoryPulse",
            subtitle = "Inventory as of $asOf",
            blocks = inventoryBlocks(asOf),
        )
    } catch (_: Exception) {
        null
    }

    /** Blocks for the on-screen preview of the dated inventory report. */
    fun inventoryPreviewBlocks(asOf: String): List<PdfExporter.Block> = try {
        inventoryBlocks(asOf)
    } catch (_: Exception) {
        emptyList()
    }

    /** On-screen preview blocks for the period report. */
    fun reportPreviewBlocks(entries: List<ProductionEntry>): List<PdfExporter.Block> = try {
        reportBlocks(entries)
    } catch (_: Exception) {
        emptyList()
    }

    private fun inventoryBlocks(asOf: String): List<PdfExporter.Block> {
    val blocks = mutableListOf<PdfExporter.Block>()
    val sent = _state.value.dispatchedStock(asOf)
    if (sent.isNotEmpty()) {
        blocks.add(PdfExporter.Block.Heading("DISPATCHED (UP TO $asOf)"))
        blocks.add(
            PdfExporter.Block.Table(
                headers = listOf("Product", "Thk", "Size", "Dispatched"),
                widths = floatArrayOf(190f, 60f, 110f, 90f),
                rows = sent.map { i ->
                    listOf(
                        i.productName,
                        i.thicknessMm?.toString() ?: "",
                        if (i.sizeLength != null && i.sizeWidth != null) "${fmtD(i.sizeLength)}x${fmtD(i.sizeWidth)}" else "",
                        i.qty.toString(),
                    )
                },
            )
        )
        val dateById = _state.value.entries.associate { it.id to it.entryDate }
        val detail = _state.value.dispatchesAsOf(asOf).sortedWith(
            compareBy<Dispatch> { dateById[it.entryId] ?: "" }.thenBy { it.createdAt ?: "" }
        )
        if (detail.isNotEmpty()) {
            blocks.add(PdfExporter.Block.Heading("DISPATCH DETAILS (UP TO $asOf)"))
            blocks.add(
                PdfExporter.Block.Table(
                    headers = listOf("Date", "Lot No", "Product", "Thk", "Size", "Qty", "Consignee", "Vehicle No"),
                    widths = floatArrayOf(62f, 52f, 78f, 32f, 56f, 36f, 108f, 70f),
                    rows = detail.map { d ->
                        listOf(
                            dateById[d.entryId] ?: "",
                            d.lotNo,
                            d.productName,
                            d.thicknessMm?.toString() ?: "",
                            if (d.sizeLength != null && d.sizeWidth != null) "${fmtD(d.sizeLength)}x${fmtD(d.sizeWidth)}" else "",
                            d.qty.toString(),
                            d.consignee ?: "",
                            d.vehicleNo ?: "",
                        )
                    },
                )
            )
        }
    }
    val processing = _state.value.processingStock(asOf)
    if (sent.isEmpty() && processing.isEmpty()) {
        blocks.add(PdfExporter.Block.Heading("Nothing to report for this date."))
    }
    if (processing.isNotEmpty()) {
        blocks.add(PdfExporter.Block.Heading("WAITING FOR PROCESSING (AS OF $asOf)"))
        blocks.add(
            PdfExporter.Block.Table(
                headers = listOf("Product", "Thk", "Size", "Pending"),
                widths = floatArrayOf(190f, 60f, 110f, 90f),
                rows = processing.map { i ->
                    listOf(
                        i.productName,
                        i.thicknessMm?.toString() ?: "",
                        if (i.sizeLength != null && i.sizeWidth != null) "${fmtD(i.sizeLength)}x${fmtD(i.sizeWidth)}" else "",
                        i.pending.toString(),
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

    /** One-tap WhatsApp-ready text summary of a day's numbers; empty when nothing happened. */
    fun dailySummaryText(dateIso: String): String {
        val s = _state.value
        val deptNames = s.departments.associate { it.id to it.name }
        val dayEntries = s.entries.filter { it.entryDate == dateIso }
        if (dayEntries.isEmpty()) return ""
        val dayIds = dayEntries.mapNotNull { it.id }.toSet()
        val sb = StringBuilder()
        val dateLabel = runCatching {
            java.time.LocalDate.parse(dateIso).format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy"))
        }.getOrDefault(dateIso)
        sb.append("*").append(s.factory?.name ?: "FactoryPulse").append(" · ").append(dateLabel).append("*\n")

        val hotPress = dayEntries.filter { s.isHotPressEntry(it) }
        if (hotPress.isNotEmpty()) {
            val lots = s.lots.filter { it.entryId in dayIds }
            sb.append("\n*Hot Press*\n")
            sb.append("Lots: ").append(lots.size).append("\n")
            sb.append("Production: ").append(lots.sumOf { it.totalQty }).append(" pcs\n")
            sb.append("Rejected: ").append(lots.sumOf { it.rejectedQty }).append(" pcs\n")
            val sqft = lots.sumOf { it.sqft ?: 0.0 }
            if (sqft > 0) sb.append("Sqft: ").append(fmtD(sqft)).append("\n")
        }

        val finishing = dayEntries.filter { s.departmentFor(it)?.isFinishing == true }
        val batches = finishing.flatMap { s.batchesFor(it) }
        if (batches.isNotEmpty()) {
            sb.append("\n*Finishing*\n")
            sb.append("Pulled: ").append(batches.sumOf { it.qtyPulled }).append(" · Ready: ").append(batches.sumOf { it.readyDispatch ?: 0 }).append("\n")
            sb.append("Pending: ").append(batches.sumOf { it.pendingProcess ?: 0 }).append(" · Repairing (B): ").append(batches.sumOf { it.repairingB ?: 0 }).append("\n")
        }

        val standard = dayEntries.filter { !s.isHotPressEntry(it) && s.departmentFor(it)?.isFinishing != true }
        if (standard.isNotEmpty()) {
            sb.append("\n*Shifts*\n")
            standard.forEach { e ->
                sb.append(deptNames[e.departmentId] ?: "").append(": ").append(e.producedQty).append("/").append(e.targetQty).append("\n")
            }
        }

        val dispatches = s.dispatches.filter { it.entryId in dayIds }
        if (dispatches.isNotEmpty()) {
            sb.append("\n*Dispatch*\n")
            sb.append("Qty: ").append(dispatches.sumOf { it.qty }).append(" pcs\n")
        }

        sb.append("\n— FactoryPulse")
        return sb.toString()
    }
}
