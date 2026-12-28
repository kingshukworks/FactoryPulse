package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_ENGLISH
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_KEYS
import app.rork.s243685zipvgq3o24cize.data.Lot
import app.rork.s243685zipvgq3o24cize.data.Product
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.data.FinishingBatch
import app.rork.s243685zipvgq3o24cize.data.ProductionItem
import app.rork.s243685zipvgq3o24cize.data.StockLine
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.components.BigNumberField
import app.rork.s243685zipvgq3o24cize.ui.components.DemoBadge
import app.rork.s243685zipvgq3o24cize.ui.components.EfficiencyBar
import app.rork.s243685zipvgq3o24cize.ui.components.SectionTitle
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** 12.5 -> "12.5", 8.0 -> "8" — for size and sqft display. */
private fun fmtD(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else String.format("%.2f", v)

private fun nowHm(): String = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

/** Chart item labels by consumable key. */
private val consumableLabels = mapOf(
    "resin" to R.string.resin,
    "maida" to R.string.maida,
    "gm" to R.string.gm_item,
    "fevicol" to R.string.fevicol,
    "melamine" to R.string.melamine,
    "hardener" to R.string.hardener,
    "liquor_ammonia" to R.string.liquor_ammonia,
    "red_oxide" to R.string.red_oxide,
    "sp" to R.string.sp_item,
)

private fun lotDateTag(iso: String): String = try {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("ddMM"))
} catch (_: Exception) {
    iso.replace("-", "")
}

/** Large labeled back control — easy to hit on the shop floor. */
@Composable
private fun BackBar(title: String, subtitle: String?, onBack: () -> Unit, badge: @Composable (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 12.dp),
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.height(48.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp),
            ) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.back),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        badge?.invoke()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewEntryScreen(state: UiState, viewModel: AppViewModel, onDone: (String?) -> Unit) {
    val context = LocalContext.current
    val allowedDepts = state.allowedDepartments
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var deptId by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableIntStateOf(0) }
    var downtime by rememberSaveable { mutableIntStateOf(0) }
    var notes by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    // Supervisors assigned to one department start with it preselected.
    if (deptId.isEmpty() && allowedDepts.size == 1) deptId = allowedDepts.first().id

    fun save() {
        if (deptId.isEmpty()) {
            error = context.getString(R.string.err_required)
            return
        }
        if (selectedDate > LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) {
            error = context.getString(R.string.err_future_date)
            return
        }
        viewModel.saveEntry(
            departmentId = deptId,
            entryDate = selectedDate,
            targetQty = target,
            downtimeMinutes = downtime,
            notes = notes,
        ) { err, offline, clientId ->
            if (err != null) {
                error = err
            } else {
                Toast.makeText(
                    context,
                    context.getString(if (offline) R.string.err_offline_saved else R.string.entry_saved),
                    Toast.LENGTH_LONG,
                ).show()
                onDone(clientId)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(bottom = 32.dp),
    ) {
        BackBar(
            title = stringResource(R.string.new_entry),
            subtitle = state.factory?.name,
            onBack = { onDone(null) },
        )

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state.isManager) {
                DateNavRow(
                    date = LocalDate.parse(selectedDate),
                    onDateChange = { selectedDate = it.format(DateTimeFormatter.ISO_LOCAL_DATE) },
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        stringResource(R.string.entry_date),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        displayDate(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.today_only_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Column {
                Text(
                    stringResource(R.string.select_department),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                if (allowedDepts.isEmpty()) {
                    Text(
                        if (state.departments.isEmpty()) stringResource(R.string.no_departments)
                        else stringResource(R.string.no_assigned_department),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        allowedDepts.forEach { dept ->
                            FilterChip(
                                selected = deptId == dept.id,
                                onClick = { deptId = dept.id },
                                label = {
                                    Text(
                                        dept.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                },
                                modifier = Modifier.height(44.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                }
            }

            BigNumberField(stringResource(R.string.target_qty), target, onChange = { target = it })
            BigNumberField(stringResource(R.string.downtime_minutes), downtime, onChange = { downtime = it })

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.notes)) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                minLines = 2,
            )

            Text(
                stringResource(R.string.plan_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            BigButton(
                text = stringResource(R.string.save_entry),
                onClick = { save() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ---------- Entry detail: lots, plan edits, finalize, delete ----------

@Composable
fun EntryDetailScreen(state: UiState, viewModel: AppViewModel, entryClientId: String, onDone: () -> Unit) {
    val context = LocalContext.current
    val entry = state.entries.firstOrNull { it.clientId == entryClientId }
    if (entry == null) {
        LaunchedEffect(Unit) { onDone() }
        Column {}
        return
    }

    val canEdit = state.canEditEntry(entry)
    val canReopen = state.canReopenEntry(entry)
    val canDelete = state.canDeleteEntry(entry)
    val dept = state.departments.firstOrNull { it.id == entry.departmentId }
    val deptName = dept?.name ?: ""
    val isHotPress = dept?.isHotPress == true
    val isDispatch = dept?.isDispatch == true
    val lots = state.lotsFor(entry)

    var showLotForm by remember { mutableStateOf(false) }
    var editingLot by remember { mutableStateOf<Lot?>(null) }
    var showFinalizeConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showChart by remember { mutableStateOf(false) }
    var chartFinalize by remember { mutableStateOf(false) }
    var showItemForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<ProductionItem?>(null) }
    var showPullFlow by remember { mutableStateOf(false) }
    var editingBatch by remember { mutableStateOf<FinishingBatch?>(null) }
    var pendingDelete by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showDispatchForm by remember { mutableStateOf(false) }

    fun toast(res: Int) = Toast.makeText(context, context.getString(res), Toast.LENGTH_LONG).show()

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(bottom = 32.dp),
    ) {
        BackBar(
            title = deptName.ifEmpty { stringResource(R.string.entry_details) },
            subtitle = displayDate(entry.entryDate),
            onBack = onDone,
            badge = { StatusBadge(isFinalized = !entry.isOpen) },
        )

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!entry.isOpen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.shift_finalized_msg),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (!canEdit) {
                Text(
                    stringResource(R.string.view_only),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            ProgressCard(entry, lots.size)

            if (!isDispatch) {
                PlanSection(state, viewModel, entry, canEdit)
            }

            if (isDispatch) {
                DispatchSection(
                    state = state,
                    viewModel = viewModel,
                    entry = entry,
                    canEdit = canEdit,
                    onAdd = { showDispatchForm = true },
                )
            }

            if (dept?.isFinishing == true) {
                FinishingSection(
                    state = state,
                    viewModel = viewModel,
                    entry = entry,
                    canEdit = canEdit,
                    onPull = { showPullFlow = true },
                    onEditBatch = { editingBatch = it },
                )
            }

            if (isHotPress) {
                ConsumablesChartCard(
                    entry = entry,
                    canEdit = canEdit,
                    onEdit = { chartFinalize = false; showChart = true },
                )
                ProductionItemsSection(
                    items = state.itemsFor(entry),
                    pendingItemIds = state.pendingItemIds,
                    canEdit = canEdit,
                    onAdd = { editingItem = null; showItemForm = true },
                    onEdit = { editingItem = it; showItemForm = true },
                    onDelete = { item -> pendingDelete = {
                        viewModel.deleteItem(item.clientId)
                        toast(R.string.item_deleted)
                    } },
                )
            }

            if (dept?.isFinishing != true && !isDispatch) Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(stringResource(R.string.lots))
                Spacer(Modifier.weight(1f))
                if (entry.isDemo) DemoBadge()
            }
            if (dept?.isFinishing != true && !isDispatch && lots.isEmpty()) {
                Text(
                    stringResource(R.string.no_lots),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                if (dept?.isFinishing != true && !isDispatch) lots.forEach { lot ->
                    LotRow(
                        lot = lot,
                        isHotPress = isHotPress,
                        editable = canEdit,
                        isPending = lot.clientId in state.pendingLotIds,
                        onEdit = { editingLot = lot; showLotForm = true },
                        onDelete = { pendingDelete = {
                            viewModel.deleteLot(lot.clientId)
                            toast(R.string.lot_deleted)
                        } },
                    )
                }
            }
            if (canEdit && !isDispatch) {
                BigButton(
                    text = stringResource(R.string.add_lot),
                    onClick = { editingLot = null; showLotForm = true },
                    icon = Icons.Filled.Add,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (canEdit) {
                BigButton(
                    text = stringResource(R.string.finalize_shift),
                    onClick = {
                        if (isHotPress && lots.isEmpty() && state.itemsFor(entry).isEmpty()) {
                            toast(R.string.err_lots_required)
                        } else if (isHotPress) {
                            // Finalize shift: auto-generate the EOD items once,
                            // then open the consumables chart to lock the shift.
                            chartFinalize = true
                            viewModel.generateEodItems(entry.clientId) {
                                showChart = true
                            }
                        } else {
                            showFinalizeConfirm = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (canReopen) {
                BigButton(
                    text = stringResource(R.string.reopen),
                    onClick = {
                        viewModel.setEntryFinalized(entry.clientId, false) { err ->
                            if (err == null) toast(R.string.entry_saved) else Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    },
                    icon = Icons.Outlined.Replay,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (canDelete) {
                BigButton(
                    text = stringResource(R.string.delete_entry),
                    onClick = { showDeleteConfirm = true },
                    icon = Icons.Filled.Delete,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
    }

    if (showLotForm) {
        if (isHotPress) {
            LotWizardCard(
                state = state,
                entry = entry,
                editing = editingLot,
                nextLotNumber = "LOT-${lotDateTag(entry.entryDate)}-${lots.size + 1}",
                template = lots.lastOrNull { it.clientId != editingLot?.clientId },
                viewModel = viewModel,
                onClose = { showLotForm = false },
                onSaved = {
                    showLotForm = false
                    toast(R.string.lot_saved)
                },
            )
        } else {
            LotFormCard(
                state = state,
                entry = entry,
                isHotPress = isHotPress,
                editing = editingLot,
                nextLotNumber = "LOT-${lotDateTag(entry.entryDate)}-${lots.size + 1}",
                viewModel = viewModel,
                onClose = { showLotForm = false },
                onSaved = {
                    showLotForm = false
                    toast(R.string.lot_saved)
                },
            )
        }
    }

    if (showPullFlow) {
        PullFlowCard(
            state = state,
            entryClientId = entry.clientId,
            viewModel = viewModel,
            onClose = { showPullFlow = false },
            onSaved = {
                showPullFlow = false
                toast(R.string.entry_saved)
            },
        )
    }

    pendingDelete?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    action()
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    if (showDispatchForm) {
        DispatchFormCard(
            state = state,
            viewModel = viewModel,
            entry = entry,
            onClose = { showDispatchForm = false },
            onSaved = {
                showDispatchForm = false
                toast(R.string.entry_saved)
            },
        )
    }

    editingBatch?.let { batch ->
        BatchFormCard(
            batch = batch,
            viewModel = viewModel,
            onClose = { editingBatch = null },
            onSaved = {
                editingBatch = null
                toast(R.string.entry_saved)
            },
        )
    }

    if (showItemForm) {
        ItemFormCard(
            state = state,
            entryClientId = entry.clientId,
            editing = editingItem,
            viewModel = viewModel,
            onClose = { showItemForm = false },
            onSaved = {
                showItemForm = false
                toast(R.string.entry_saved)
            },
        )
    }

    if (showChart) {
        ConsumablesChartDialog(
            entry = entry,
            viewModel = viewModel,
            finalizeAfter = chartFinalize,
            onDismiss = { showChart = false },
        )
    }

    if (showFinalizeConfirm) {
        AlertDialog(
            onDismissRequest = { showFinalizeConfirm = false },
            title = { Text(stringResource(R.string.finalize_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.finalize_confirm_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    showFinalizeConfirm = false
                    viewModel.setEntryFinalized(entry.clientId, true) { err ->
                        if (err == null) toast(R.string.shift_finalized_toast) else Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                    }
                }) {
                    Text(stringResource(R.string.finalize_shift), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinalizeConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.delete_entry), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_entry_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    viewModel.deleteEntry(entry.clientId) { err ->
                        if (err == null) {
                            toast(R.string.entry_deleted)
                            onDone()
                        } else {
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    }
                }) {
                    Text(stringResource(R.string.delete_entry), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun StatusBadge(isFinalized: Boolean) {
    val bg = if (isFinalized) Color(0xFF2E7D32) else Color(0xFFC77700)
    Card(
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(containerColor = bg.copy(alpha = 0.14f)),
    ) {
        Text(
            stringResource(if (isFinalized) R.string.status_finalized else R.string.status_open),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = bg,
        )
    }
}

@Composable
private fun ProgressCard(entry: ProductionEntry, lotCount: Int) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                stringResource(R.string.progress),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${entry.producedQty}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    " / ${entry.targetQty}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                )
            }
            Spacer(Modifier.height(10.dp))
            EfficiencyBar(entry.efficiency, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Text(
                "${entry.efficiency}% ${stringResource(R.string.efficiency)}" +
                    "  ·  ${stringResource(R.string.good_output)} ${entry.goodQty}" +
                    "  ·  ${stringResource(R.string.rejections)} ${entry.rejectedQty}" +
                    "  ·  ${stringResource(R.string.pending)} ${entry.pendingQty}" +
                    "  ·  ${stringResource(R.string.lots)} $lotCount",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun PlanSection(state: UiState, viewModel: AppViewModel, entry: ProductionEntry, canEdit: Boolean) {
    var editingPlan by remember(entry.clientId) { mutableStateOf(false) }
    var target by remember(entry.clientId, entry.targetQty) { mutableIntStateOf(entry.targetQty) }
    var downtime by remember(entry.clientId, entry.downtimeMinutes) { mutableIntStateOf(entry.downtimeMinutes) }
    var notes by remember(entry.clientId, entry.notes) { mutableStateOf(entry.notes ?: "") }
    val context = LocalContext.current

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.plan_details),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (canEdit && !editingPlan) {
                    TextButton(onClick = { editingPlan = true }) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.edit_plan),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            if (editingPlan) {
                BigNumberField(stringResource(R.string.target_qty), target, onChange = { target = it })
                BigNumberField(stringResource(R.string.downtime_minutes), downtime, onChange = { downtime = it })
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    minLines = 2,
                )
                BigButton(
                    text = stringResource(R.string.save_plan),
                    onClick = {
                        viewModel.updateEntryPlan(entry.clientId, target, downtime, notes) { err ->
                            if (err == null) editingPlan = false
                            else Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    "${stringResource(R.string.target)}: ${entry.targetQty}" +
                        "   ·   ${stringResource(R.string.downtime)}: ${entry.downtimeMinutes}m",
                    style = MaterialTheme.typography.bodyMedium,
                )
                entry.notes?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun LotRow(
    lot: Lot,
    isHotPress: Boolean,
    editable: Boolean,
    isPending: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    lot.lotNumber.ifEmpty { "—" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (isPending) {
                    Text(
                        stringResource(R.string.pending_sync),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                if (editable) {
                    TextButton(onClick = onEdit, modifier = Modifier.height(40.dp)) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    TextButton(onClick = onDelete, modifier = Modifier.height(40.dp)) {
                        Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Text(
                "${stringResource(R.string.items_in_lot)} ${lot.totalQty}" +
                    "  ·  ${stringResource(R.string.good_output)} ${lot.goodQty}" +
                    "  ·  ${stringResource(R.string.rejections)} ${lot.rejectedQty}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            lot.rejectionReason?.let {
                Text(
                    "${stringResource(R.string.rejection_reason)}: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (isHotPress && lot.sizeLength != null) {
                val size = if (lot.sizeWidth != null) "${fmtD(lot.sizeLength)} x ${fmtD(lot.sizeWidth)} ft" else "${fmtD(lot.sizeLength)} ft"
                val sqft = lot.sqft?.let { "  ·  ${stringResource(R.string.sqft_label)} ${fmtD(it)}" } ?: ""
                Text(
                    "${stringResource(R.string.size_ft)} $size  ·  ${stringResource(R.string.thickness_mm)} ${lot.thicknessMm ?: "—"}  ·  ${stringResource(R.string.ply_label)} ${lot.ply ?: "—"}  ·  ${lot.totalQty} ${stringResource(R.string.pcs)}$sqft",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val details = listOfNotNull(
                    lot.pressure?.let { "${stringResource(R.string.pressure)} $it" },
                    lot.temperature?.let { "${stringResource(R.string.temperature)} $it" },
                    lot.inTime?.let { "In $it" },
                    lot.outTime?.let { "Out $it" },
                ).joinToString("  ·  ")
                if (details.isNotEmpty()) {
                    Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                lot.productName?.let {
                    Text(
                        "${stringResource(R.string.product_name)}: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Hot Press lot entry in 3 small steps: sheets, size, press details. */
@Composable
private fun LotWizardCard(
    state: UiState,
    entry: ProductionEntry,
    editing: Lot?,
    nextLotNumber: String,
    template: Lot?,
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    // The previous lot of this shift pre-fills everything that usually repeats.
    val src: Lot? = editing ?: template
    var step by remember { mutableIntStateOf(0) }
    var lotNo by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.lotNumber ?: nextLotNumber) }
    var items by remember(editing?.clientId, template?.clientId) { mutableIntStateOf(editing?.totalQty ?: 12) }
    var rejected by remember(editing?.clientId, template?.clientId) { mutableIntStateOf(editing?.rejectedQty ?: 0) }
    var reason by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.rejectionReason ?: "") }
    var lengthFt by remember(editing?.clientId, template?.clientId) {
        mutableStateOf(editing?.sizeLength?.let { fmtD(it) } ?: src?.sizeLength?.let { fmtD(it) } ?: "")
    }
    var widthFt by remember(editing?.clientId, template?.clientId) {
        mutableStateOf(editing?.sizeWidth?.let { fmtD(it) } ?: src?.sizeWidth?.let { fmtD(it) } ?: "")
    }
    var thickness by remember(editing?.clientId, template?.clientId) {
        mutableStateOf(editing?.thicknessMm?.toString() ?: src?.thicknessMm?.toString() ?: "")
    }
    var ply by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.ply ?: src?.ply ?: "") }
    var pressure by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.pressure ?: src?.pressure ?: "") }
    var temperature by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.temperature ?: src?.temperature ?: "") }
    var inTime by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.inTime ?: "") }
    var outTime by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.outTime ?: "") }
    var productName by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.productName ?: src?.productName ?: "") }
    var glueLine by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.glueLine ?: src?.glueLine ?: "") }
    var naValue by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.naValue ?: src?.naValue ?: "") }
    var notesVal by remember(editing?.clientId, template?.clientId) { mutableStateOf(editing?.notes ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val good = (items - rejected).coerceAtLeast(0)
    val productCatalog = state.productCatalog()

    // Thickness choices depend on what is being pressed: doors are 30-40 mm.
    val category = state.products
        .firstOrNull { it.name.equals(productName.trim(), ignoreCase = true) }?.category ?: ""
    val thicknessOptions = if (category.contains("door", ignoreCase = true)) {
        listOf("30", "32", "34", "36", "38", "40")
    } else {
        listOf("6", "9", "12", "16", "19")
    }
    val sizeOptions = listOf("8x4", "7x4", "6x4", "5x4", "8x3", "7x3", "6x3", "5x3")
    val plyOptions = listOf("3", "5", "7", "9")

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(if (editing == null) R.string.add_lot else R.string.edit_lot),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.step_of, step + 1, 3),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (i <= step) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (step == 0) {
                    ProductField(stringResource(R.string.product_name), productName, { productName = it }, productCatalog, Modifier.fillMaxWidth())
                    BigNumberField(stringResource(R.string.items_in_lot), items, onChange = { items = it })
                    BigNumberField(stringResource(R.string.rejected_qty), rejected, onChange = { rejected = it })
                    Text(
                        "${stringResource(R.string.good_output)}: $good",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(stringResource(R.string.rejection_reason_optional)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        minLines = 1,
                    )
                }
                if (step == 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            stringResource(R.string.size_ft),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        WizardChips(
                            options = sizeOptions,
                            isSelected = { opt ->
                                val (a, b) = opt.split("x")
                                lengthFt == a && widthFt == b
                            },
                            onSelect = { opt ->
                                val (a, b) = opt.split("x")
                                lengthFt = a
                                widthFt = b
                            },
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HpField(stringResource(R.string.length_ft), lengthFt, { lengthFt = it }, Modifier.weight(1f), number = true)
                            HpField(stringResource(R.string.width_ft), widthFt, { widthFt = it }, Modifier.weight(1f), number = true)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            stringResource(R.string.thickness_mm),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        WizardChips(options = thicknessOptions, selected = thickness, onSelect = { thickness = it })
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            HpField(stringResource(R.string.thickness_mm), thickness, { thickness = it }, Modifier.weight(1f), number = true)
                            HpField(stringResource(R.string.ply_label), ply, { ply = it }, Modifier.weight(1f), number = true)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            stringResource(R.string.ply_label),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        WizardChips(options = plyOptions, selected = ply, onSelect = { ply = it })
                    }
                    val sqftPreview = lengthFt.toDoubleOrNull()?.let { l ->
                        widthFt.toDoubleOrNull()?.let { w -> l * w * items }
                    }
                    if (sqftPreview != null && sqftPreview > 0) {
                        Text(
                            "${stringResource(R.string.sqft_label)}: ${fmtD(sqftPreview)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (step == 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HpField(stringResource(R.string.pressure), pressure, { pressure = it }, Modifier.weight(1f), number = true)
                        HpField(stringResource(R.string.temperature), temperature, { temperature = it }, Modifier.weight(1f), number = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        HpField(stringResource(R.string.in_time), inTime, { inTime = it }, Modifier.weight(1f))
                        TextButton(onClick = { inTime = nowHm() }, modifier = Modifier.height(56.dp)) { Text(stringResource(R.string.now_btn)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        HpField(stringResource(R.string.out_time), outTime, { outTime = it }, Modifier.weight(1f))
                        TextButton(onClick = { outTime = nowHm() }, modifier = Modifier.height(56.dp)) { Text(stringResource(R.string.now_btn)) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HpField(stringResource(R.string.glue_line), glueLine, { glueLine = it }, Modifier.weight(1f))
                        HpField(stringResource(R.string.na_field), naValue, { naValue = it }, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = lotNo,
                        onValueChange = { lotNo = it },
                        label = { Text(stringResource(R.string.lot_number)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                    )
                    OutlinedTextField(
                        value = notesVal,
                        onValueChange = { notesVal = it },
                        label = { Text(stringResource(R.string.lot_notes_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        minLines = 1,
                    )
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (step > 0) {
                    TextButton(
                        onClick = { step -= 1; error = null },
                        modifier = Modifier.height(56.dp),
                    ) {
                        Text(stringResource(R.string.back), fontWeight = FontWeight.SemiBold)
                    }
                }
                BigButton(
                    text = stringResource(if (step < 2) R.string.next else R.string.save_entry),
                    onClick = {
                        if (step == 0 && items < 1) {
                            error = context.getString(R.string.err_lot_items)
                            return@BigButton
                        }
                        if (step < 2) {
                            step += 1
                            error = null
                        } else {
                            val rej = rejected.coerceIn(0, items)
                            val len = lengthFt.toDoubleOrNull()
                            val wid = widthFt.toDoubleOrNull()
                            val thick = thickness.toIntOrNull()
                            if (glueLine.trim().isEmpty()) {
                                error = context.getString(R.string.err_glue_required)
                                return@BigButton
                            }
                            if (naValue.trim().isEmpty()) {
                                error = context.getString(R.string.err_na_required)
                                return@BigButton
                            }
                            if (editing == null) {
                                viewModel.addLot(
                                    entry.clientId, lotNo, items, rej, reason,
                                    len, wid, thick, ply, pressure, temperature,
                                    inTime, outTime, productName,
                                    glueLine = glueLine.trim().takeIf { it.isNotEmpty() },
                                    naValue = naValue.trim().takeIf { it.isNotEmpty() },
                                    notes = notesVal.trim().takeIf { it.isNotEmpty() },
                                ) { err ->
                                    if (err == null) onSaved() else error = err
                                }
                            } else {
                                viewModel.updateLot(
                                    editing.clientId, lotNo, items, rej, reason,
                                    len, wid, thick, ply, pressure, temperature,
                                    inTime, outTime, productName,
                                    glueLine = glueLine.trim().takeIf { it.isNotEmpty() },
                                    naValue = naValue.trim().takeIf { it.isNotEmpty() },
                                    notes = notesVal.trim().takeIf { it.isNotEmpty() },
                                ) { err ->
                                    if (err == null) onSaved() else error = err
                                }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Horizontally scrolling chip row for common values: no keyboard needed. */
@Composable
private fun WizardChips(
    options: List<String>,
    selected: String? = null,
    isSelected: ((String) -> Boolean)? = null,
    onSelect: (String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { v ->
            val active = isSelected?.invoke(v) ?: selected == v
            FilterChip(
                selected = active,
                onClick = { onSelect(v) },
                label = { Text(v, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.height(44.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun LotFormCard(
    state: UiState,
    entry: ProductionEntry,
    isHotPress: Boolean,
    editing: Lot?,
    nextLotNumber: String,
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    var lotNo by remember(editing?.clientId) { mutableStateOf(editing?.lotNumber ?: nextLotNumber) }
    var items by remember(editing?.clientId) { mutableIntStateOf(editing?.totalQty ?: if (isHotPress) 12 else 0) }
    var rejected by remember(editing?.clientId) { mutableIntStateOf(editing?.rejectedQty ?: 0) }
    var reason by remember(editing?.clientId) { mutableStateOf(editing?.rejectionReason ?: "") }
    var lengthFt by remember(editing?.clientId) { mutableStateOf(editing?.sizeLength?.let { fmtD(it) } ?: "") }
    var widthFt by remember(editing?.clientId) { mutableStateOf(editing?.sizeWidth?.let { fmtD(it) } ?: "") }
    var thickness by remember(editing?.clientId) { mutableStateOf(editing?.thicknessMm?.toString() ?: "") }
    var ply by remember(editing?.clientId) { mutableStateOf(editing?.ply ?: "") }
    var pressure by remember(editing?.clientId) { mutableStateOf(editing?.pressure ?: "") }
    var temperature by remember(editing?.clientId) { mutableStateOf(editing?.temperature ?: "") }
    var inTime by remember(editing?.clientId) { mutableStateOf(editing?.inTime ?: "") }
    var outTime by remember(editing?.clientId) { mutableStateOf(editing?.outTime ?: "") }
    var productName by remember(editing?.clientId) { mutableStateOf(editing?.productName ?: "") }
    var glueLine by remember(editing?.clientId) { mutableStateOf(editing?.glueLine ?: "") }
    var naValue by remember(editing?.clientId) { mutableStateOf(editing?.naValue ?: "") }
    var notesVal by remember(editing?.clientId) { mutableStateOf(editing?.notes ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val good = (items - rejected).coerceAtLeast(0)
    val productCatalog = state.productCatalog()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (editing == null) R.string.add_lot else R.string.edit_lot),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
            OutlinedTextField(
                value = lotNo,
                onValueChange = { lotNo = it },
                label = { Text(stringResource(R.string.lot_number)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
            )
            if (isHotPress) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.length_ft), lengthFt, { lengthFt = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.width_ft), widthFt, { widthFt = it }, Modifier.weight(1f), number = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.thickness_mm), thickness, { thickness = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.ply_label), ply, { ply = it }, Modifier.weight(1f), number = true)
                }
            }
            BigNumberField(stringResource(R.string.items_in_lot), items, onChange = { items = it })
            if (isHotPress) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.pressure), pressure, { pressure = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.temperature), temperature, { temperature = it }, Modifier.weight(1f), number = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    HpField(stringResource(R.string.in_time), inTime, { inTime = it }, Modifier.weight(1f))
                    TextButton(onClick = { inTime = nowHm() }, modifier = Modifier.height(56.dp)) { Text(stringResource(R.string.now_btn)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    HpField(stringResource(R.string.out_time), outTime, { outTime = it }, Modifier.weight(1f))
                    TextButton(onClick = { outTime = nowHm() }, modifier = Modifier.height(56.dp)) { Text(stringResource(R.string.now_btn)) }
                }
                ProductField(stringResource(R.string.product_name), productName, { productName = it }, productCatalog, Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.glue_line), glueLine, { glueLine = it }, Modifier.weight(1f))
                    HpField(stringResource(R.string.na_field), naValue, { naValue = it }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = notesVal,
                    onValueChange = { notesVal = it },
                    label = { Text(stringResource(R.string.lot_notes_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    minLines = 1,
                )
                val sqftPreview = lengthFt.toDoubleOrNull()?.let { l ->
                    widthFt.toDoubleOrNull()?.let { w -> l * w * items }
                }
                if (sqftPreview != null && sqftPreview > 0) {
                    Text(
                        "${stringResource(R.string.sqft_label)}: ${fmtD(sqftPreview)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            BigNumberField(stringResource(R.string.rejected_qty), rejected, onChange = { rejected = it })
            Text(
                "${stringResource(R.string.good_output)}: $good",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text(stringResource(R.string.rejection_reason_optional)) },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                minLines = 1,
            )
                    error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            BigButton(
                text = stringResource(R.string.save_entry),
                onClick = {
                        if (items < 1) {
                            error = context.getString(R.string.err_lot_items)
                        } else {
                            val rej = rejected.coerceIn(0, items)
                            val len = lengthFt.toDoubleOrNull()
                        val wid = widthFt.toDoubleOrNull()
                        val thick = thickness.toIntOrNull()
                        if (editing == null) {
                                viewModel.addLot(
                                    entry.clientId, lotNo, items, rej, reason,
                                    len, wid, thick, ply, pressure, temperature,
                                    inTime, outTime, productName,
                                    glueLine = glueLine.trim().takeIf { it.isNotEmpty() },
                                    naValue = naValue.trim().takeIf { it.isNotEmpty() },
                                    notes = notesVal.trim().takeIf { it.isNotEmpty() },
                                ) { err ->
                                    if (err == null) onSaved() else error = err
                                }
                            } else {
                                viewModel.updateLot(
                                    editing.clientId, lotNo, items, rej, reason,
                                    len, wid, thick, ply, pressure, temperature,
                                    inTime, outTime, productName,
                                    glueLine = glueLine.trim().takeIf { it.isNotEmpty() },
                                    naValue = naValue.trim().takeIf { it.isNotEmpty() },
                                    notes = notesVal.trim().takeIf { it.isNotEmpty() },
                                ) { err ->
                                    if (err == null) onSaved() else error = err
                                }
                            }
                        }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}

/** End-of-day production sheet: Sl. no, size, thickness, pcs, sqft, glue line, N.A, product. */
@Composable
private fun ProductionItemsSection(
    items: List<ProductionItem>,
    pendingItemIds: Set<String>,
    canEdit: Boolean,
    onAdd: () -> Unit,
    onEdit: (ProductionItem) -> Unit,
    onDelete: (ProductionItem) -> Unit,
    onAutoGenerate: (() -> Unit)? = null,
) {
    SectionTitle(stringResource(R.string.production_items))
    Text(
        stringResource(R.string.production_items_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (items.isEmpty()) {
        Text(
            stringResource(R.string.no_items),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        items.forEachIndexed { index, item ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${stringResource(R.string.sl_no)} ${index + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        if (item.clientId in pendingItemIds) {
                            Text(
                                stringResource(R.string.pending_sync),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (canEdit) {
                            TextButton(onClick = { onEdit(item) }, modifier = Modifier.height(40.dp)) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            TextButton(onClick = { onDelete(item) }, modifier = Modifier.height(40.dp)) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    val size = if (item.sizeLength != null && item.sizeWidth != null)
                        "${fmtD(item.sizeLength)} x ${fmtD(item.sizeWidth)} ft"
                    else if (item.sizeLength != null) "${fmtD(item.sizeLength)} ft" else ""
                    val details = listOfNotNull(
                        if (size.isNotEmpty()) "${stringResource(R.string.size_ft)} $size" else null,
                        item.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                        "${stringResource(R.string.pcs)} ${item.pcs}",
                        if (item.rejectedPcs > 0) "${stringResource(R.string.rejected_pcs)} ${item.rejectedPcs}" else null,
                        item.sqft?.let { "${stringResource(R.string.sqft_label)} ${fmtD(it)}" },
                    ).joinToString("  ·  ")
                    if (details.isNotEmpty()) {
                        Text(details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val extras = listOfNotNull(
                        item.ply?.let { "${stringResource(R.string.ply_label)} $it" },
                        item.outTime?.let { "${stringResource(R.string.out_time)} $it" },
                        item.glueLine?.let { "${stringResource(R.string.glue_line)} $it" },
                        item.naValue?.let { "${stringResource(R.string.na_field)} $it" },
                        item.productName?.let { "${stringResource(R.string.product_name)} $it" },
                    ).joinToString("  ·  ")
                    if (extras.isNotEmpty()) {
                        Text(extras, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    if (canEdit && onAutoGenerate != null) {
        BigButton(
            text = stringResource(R.string.auto_generate_eod),
            onClick = onAutoGenerate,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    if (canEdit) {
        BigButton(
            text = stringResource(R.string.add_production_item),
            onClick = onAdd,
            icon = Icons.Filled.Add,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Full-screen form for one end-of-day production item row. */
@Composable
private fun ItemFormCard(
    state: UiState,
    entryClientId: String,
    editing: ProductionItem?,
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    var lengthFt by remember(editing?.clientId) { mutableStateOf(editing?.sizeLength?.let { fmtD(it) } ?: "") }
    var widthFt by remember(editing?.clientId) { mutableStateOf(editing?.sizeWidth?.let { fmtD(it) } ?: "") }
    var thickness by remember(editing?.clientId) { mutableStateOf(editing?.thicknessMm?.toString() ?: "") }
    var pcs by remember(editing?.clientId) { mutableStateOf(editing?.pcs?.toString() ?: "") }
    var rejected by remember(editing?.clientId) { mutableStateOf(editing?.rejectedPcs?.let { if (it == 0) "" else it.toString() } ?: "") }
    var ply by remember(editing?.clientId) { mutableStateOf(editing?.ply ?: "") }
    var outTime by remember(editing?.clientId) { mutableStateOf(editing?.outTime ?: "") }
    var glueLine by remember(editing?.clientId) { mutableStateOf(editing?.glueLine ?: "") }
    var naValue by remember(editing?.clientId) { mutableStateOf(editing?.naValue ?: "") }
    var productName by remember(editing?.clientId) { mutableStateOf(editing?.productName ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val productCatalog = state.productCatalog()

    val sqftPreview = pcs.toIntOrNull()?.let { p ->
        lengthFt.toDoubleOrNull()?.let { l ->
            widthFt.toDoubleOrNull()?.let { w -> l * w * p }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(if (editing == null) R.string.add_production_item else R.string.edit_production_item),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.length_ft), lengthFt, { lengthFt = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.width_ft), widthFt, { widthFt = it }, Modifier.weight(1f), number = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.thickness_mm), thickness, { thickness = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.pcs), pcs, { pcs = it }, Modifier.weight(1f), number = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HpField(stringResource(R.string.ply_label), ply, { ply = it }, Modifier.weight(1f), number = true)
                    HpField(stringResource(R.string.out_time), outTime, { outTime = it }, Modifier.weight(1f))
                }
                HpField(stringResource(R.string.rejected_pcs), rejected, { rejected = it }, Modifier.fillMaxWidth(), number = true)
                if (sqftPreview != null && sqftPreview > 0) {
                    Text(
                        "${stringResource(R.string.sqft_label)}: ${fmtD(sqftPreview)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                HpField(stringResource(R.string.glue_line), glueLine, { glueLine = it }, Modifier.fillMaxWidth())
                HpField(stringResource(R.string.na_field), naValue, { naValue = it }, Modifier.fillMaxWidth())
                ProductField(stringResource(R.string.product_name), productName, { productName = it }, productCatalog, Modifier.fillMaxWidth())
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            BigButton(
                text = stringResource(R.string.save_entry),
                onClick = {
                    val pcsVal = pcs.toIntOrNull()
                    val rejVal = rejected.toIntOrNull() ?: 0
                    if (pcsVal == null || pcsVal < 0) {
                        error = context.getString(R.string.err_pcs)
                    } else if (rejVal < 0 || rejVal > pcsVal) {
                        error = context.getString(R.string.err_rejected_range)
                    } else if (glueLine.trim().isEmpty()) {
                        error = context.getString(R.string.err_glue_required)
                    } else if (naValue.trim().isEmpty()) {
                        error = context.getString(R.string.err_na_required)
                    } else {
                        val sl = lengthFt.toDoubleOrNull()
                        val sw = widthFt.toDoubleOrNull()
                        val th = thickness.toIntOrNull()
                        if (editing == null) {
                            viewModel.addItem(entryClientId, sl, sw, th, pcsVal, rejVal, glueLine, naValue, productName, ply = ply.trim().takeIf { it.isNotEmpty() }, outTime = outTime.trim().takeIf { it.isNotEmpty() }) { err2 ->
                                if (err2 == null) onSaved() else error = err2
                            }
                        } else {
                            viewModel.updateItem(editing.clientId, sl, sw, th, pcsVal, rejVal, glueLine, naValue, productName, ply = ply.trim().takeIf { it.isNotEmpty() }, outTime = outTime.trim().takeIf { it.isNotEmpty() }) { err2 ->
                                if (err2 == null) onSaved() else error = err2
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}

/** Finishing workflow: Hot Press stock pulls, check reports, final inventory. */
@Composable
private fun FinishingSection(
    state: UiState,
    viewModel: AppViewModel,
    entry: ProductionEntry,
    canEdit: Boolean,
    onPull: () -> Unit,
    onEditBatch: (FinishingBatch) -> Unit,
) {
    val batches = state.batchesFor(entry)
    SectionTitle(stringResource(R.string.finishing_stock))
    if (canEdit) {
        Button(
            onClick = onPull,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(stringResource(R.string.pull_for_processing), fontWeight = FontWeight.SemiBold)
        }
    }
    val stock = remember(state.items, state.entries, state.batches) { state.hpStock() }
    if (stock.isEmpty()) {
        Text(
            stringResource(R.string.no_stock),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        stock.forEach { line ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        line.productName.replaceFirstChar { it.uppercase() }.ifEmpty { "—" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    val size = if (line.sizeLength != null && line.sizeWidth != null)
                        "${fmtD(line.sizeLength)} x ${fmtD(line.sizeWidth)} ft" else ""
                    Text(
                        listOfNotNull(
                            line.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                            if (size.isNotEmpty()) size else null,
                            "${stringResource(R.string.available)} ${line.available}",
                            "${stringResource(R.string.production_date)} ${displayDate(line.productionDate)}",
                        ).joinToString("  ·  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    SectionTitle(stringResource(R.string.processing_batches))
    if (batches.isEmpty()) {
        Text(
            stringResource(R.string.no_batches),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        batches.forEachIndexed { index, batch ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "#${index + 1}  ${batch.productName.replaceFirstChar { it.uppercase() }.ifEmpty { "—" } }}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        if (batch.clientId in state.pendingBatchIds) {
                            Text(
                                stringResource(R.string.pending_sync),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (canEdit) {
                            TextButton(onClick = { onEditBatch(batch) }, modifier = Modifier.height(40.dp)) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    val size = if (batch.sizeLength != null && batch.sizeWidth != null)
                        "${fmtD(batch.sizeLength)} x ${fmtD(batch.sizeWidth)} ft" else ""
                    Text(
                        listOfNotNull(
                            "${stringResource(R.string.pulled)} ${batch.qtyPulled}",
                            batch.lotNo?.takeIf { it.isNotEmpty() }?.let { "${stringResource(R.string.lot_no)} $it" },
                            batch.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                            if (size.isNotEmpty()) size else null,
                            batch.productionDate?.let { "${stringResource(R.string.production_date)} ${displayDate(it)}" },
                        ).joinToString("  ·  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.first_checking),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        listOfNotNull(
                            batch.bocketPcs?.let { "${stringResource(R.string.bocket_pcs)} $it" },
                            batch.checkThickness?.let { "${stringResource(R.string.check_thickness)} $it" },
                            batch.pendingProcess?.let { "${stringResource(R.string.pending_process)} $it" },
                        ).joinToString("  ·  ").ifEmpty { "—" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        stringResource(R.string.final_checking),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        listOfNotNull(
                            batch.readyDispatch?.let { "${stringResource(R.string.ready_dispatch)} $it" },
                            batch.repairingB?.let { "${stringResource(R.string.repairing_b)} $it" },
                        ).joinToString("  ·  ").ifEmpty { "—" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    val inventory = remember(state.batches, state.dispatches) { state.finalInventory() }
    if (inventory.isNotEmpty()) {
        SectionTitle(stringResource(R.string.final_inventory))
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                inventory.forEach { line ->
                    val size = if (line.sizeLength != null && line.sizeWidth != null)
                        "${fmtD(line.sizeLength)} x ${fmtD(line.sizeWidth)} ft" else ""
                    Text(
                        "${line.productName.replaceFirstChar { it.uppercase() }.ifEmpty { "—" } }}  ·  " +
                            listOfNotNull(
                                line.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                                if (size.isNotEmpty()) size else null,
                            ).joinToString("  ·  ") + "  ·  ${stringResource(R.string.ready_dispatch)} ${line.ready}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/** Dispatch department: the dispatch log for this shift + a button to record one. */
@Composable
private fun DispatchSection(
    state: UiState,
    viewModel: AppViewModel,
    entry: ProductionEntry,
    canEdit: Boolean,
    onAdd: () -> Unit,
) {
    val rows = remember(state.dispatches, entry.clientId) { state.dispatchesFor(entry) }
    var confirmDelete by remember { mutableStateOf<String?>(null) }
    SectionTitle(stringResource(R.string.dispatch_log))
    if (rows.isEmpty()) {
        Text(
            stringResource(R.string.no_dispatches),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        Text(
            "${stringResource(R.string.dispatch_qty)}: ${rows.sumOf { it.qty }} ${stringResource(R.string.pcs)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        rows.forEachIndexed { index, d ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "#${index + 1}  ${stringResource(R.string.lot_no)} ${d.lotNo}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        if (d.clientId in state.pendingDispatchIds) {
                            Text(
                                stringResource(R.string.pending_sync),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        if (canEdit) {
                            TextButton(onClick = { confirmDelete = d.clientId }, modifier = Modifier.height(40.dp)) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    val size = if (d.sizeLength != null && d.sizeWidth != null)
                        "${fmtD(d.sizeLength)} x ${fmtD(d.sizeWidth)} ft" else ""
                    Text(
                        listOfNotNull(
                            d.productName.replaceFirstChar { it.uppercase() }.ifEmpty { null },
                            d.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                            size.ifEmpty { null },
                            "${stringResource(R.string.dispatch_qty)} ${d.qty}",
                        ).joinToString("  ·  "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val extras = listOfNotNull(
                        d.consignee?.let { "${stringResource(R.string.consignee)} $it" },
                        d.vehicleNo?.let { "${stringResource(R.string.vehicle_no)} $it" },
                    ).joinToString("  ·  ")
                    if (extras.isNotEmpty()) {
                        Text(extras, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    confirmDelete?.let { cid ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(R.string.delete_confirm_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = null
                    viewModel.deleteDispatch(cid)
                }) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
    if (canEdit) {
        BigButton(
            text = stringResource(R.string.record_dispatch),
            onClick = onAdd,
            icon = Icons.Filled.Add,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Full-screen form to record one dispatch against a finishing lot. */
@Composable
private fun DispatchFormCard(
    state: UiState,
    viewModel: AppViewModel,
    entry: ProductionEntry,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    val lines = remember { mutableStateListOf(DispatchLine()) }
    var consignee by rememberSaveable { mutableStateOf("") }
    var vehicle by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val knownLots = remember(state.batches) {
        state.batches.mapNotNull { b -> b.lotNo?.trim()?.takeIf { it.isNotEmpty() } }
            .distinctBy { it.lowercase() }
            .sorted()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.record_dispatch),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(R.string.pick_lots_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (knownLots.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        knownLots.forEach { lot ->
                            FilterChip(
                                selected = lines.any { it.lotNo.equals(lot, ignoreCase = true) },
                                onClick = {
                                    val empty = lines.firstOrNull { it.lotNo.isBlank() }
                                    if (empty != null) empty.lotNo = lot else lines.add(DispatchLine(lotNo = lot))
                                },
                                label = { Text(lot) },
                                modifier = Modifier.height(40.dp),
                            )
                        }
                    }
                }
                lines.forEachIndexed { i, line ->
                    val lineAvail = state.lotReady(line.lotNo)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        HpField(
                            "${stringResource(R.string.lot_no)} ${i + 1}",
                            line.lotNo,
                            { line.lotNo = it },
                            Modifier.weight(1f),
                        )
                        HpField(
                            stringResource(R.string.dispatch_qty),
                            line.qty,
                            { line.qty = it.filter { c -> c.isDigit() } },
                            Modifier.weight(1f),
                            number = true,
                        )
                        if (lines.size > 1) {
                            TextButton(onClick = { lines.removeAt(i) }, modifier = Modifier.height(48.dp)) {
                                Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (line.lotNo.isNotBlank()) {
                        Text(
                            "${stringResource(R.string.ready_dispatch)}: $lineAvail ${stringResource(R.string.pcs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                TextButton(onClick = { lines.add(DispatchLine()) }, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.add_lot_line))
                }
                HpField(stringResource(R.string.consignee), consignee, { consignee = it }, Modifier.fillMaxWidth())
                HpField(stringResource(R.string.vehicle_no), vehicle, { vehicle = it }, Modifier.fillMaxWidth())
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            BigButton(
                text = stringResource(R.string.save_entry),
                onClick = {
                    val valid = lines.filter { it.lotNo.isNotBlank() || it.qty.isNotBlank() }
                    val badLine = valid.firstOrNull {
                        it.lotNo.isBlank() || it.qty.toIntOrNull()?.let { q -> q > 0 && q <= state.lotReady(it.lotNo) } != true
                    }
                    val lots = valid.map { it.lotNo.trim().lowercase() }
                    when {
                        valid.isEmpty() -> error = context.getString(R.string.err_dispatch_lot)
                        badLine != null -> error = context.getString(R.string.err_dispatch_qty)
                        lots.size != lots.distinct().size -> error = context.getString(R.string.err_dispatch_duplicate)
                        else -> {
                            fun saveLine(i: Int) {
                                if (i >= valid.size) {
                                    onSaved()
                                    return
                                }
                                viewModel.addDispatch(
                                    entry.clientId,
                                    valid[i].lotNo.trim(),
                                    valid[i].qty.toInt(),
                                    consignee,
                                    vehicle,
                                ) { err ->
                                    if (err == null) saveLine(i + 1) else error = err
                                }
                            }
                            saveLine(0)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}

/** Full-screen 3-step pull flow: choose a date, choose the stock, enter the pcs. */
@Composable
private fun PullFlowCard(
    state: UiState,
    entryClientId: String,
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    var step by rememberSaveable { mutableIntStateOf(1) }
    var chosenDate by rememberSaveable { mutableStateOf<String?>(null) }
    var chosenLine by remember { mutableStateOf<StockLine?>(null) }
    var qty by remember { mutableStateOf("") }
    var lotNo by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val stock = state.hpStock()
    val pending = state.pendingPullStock(entryClientId)
    val allStock = stock + pending
    val dates = allStock.map { it.productionDate }.distinct().sortedDescending()
    val linesForDate = chosenDate?.let { d -> allStock.filter { it.productionDate == d } } ?: emptyList()

    BackHandler {
        if (step > 1) {
            step -= 1
            error = null
        } else onClose()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(
                        when (step) {
                            1 -> R.string.pull_choose_date
                            2 -> R.string.pull_choose_stock
                            else -> R.string.pull_for_processing
                        }
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (step) {
                    1 -> if (dates.isEmpty()) {
                        Text(
                            stringResource(R.string.no_stock),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else dates.forEach { d ->
                        val lines = stock.filter { it.productionDate == d }
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().clickable { chosenDate = d; step = 2 },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(displayDate(d), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${lines.sumOf { it.available }} ${stringResource(R.string.pcs_available)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    2 -> if (linesForDate.isEmpty()) {
                        Text(
                            stringResource(R.string.no_stock),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else linesForDate.forEach { line ->
                        val size = if (line.sizeLength != null && line.sizeWidth != null)
                            "${fmtD(line.sizeLength)} x ${fmtD(line.sizeWidth)} ft" else ""
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().clickable { chosenLine = line; qty = line.available.toString(); step = 3 },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    line.productName.replaceFirstChar { it.uppercase() }.ifEmpty { "—" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    listOfNotNull(
                                        if (line.fromPending) stringResource(R.string.from_pending) else null,
                                        line.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                                        if (size.isNotEmpty()) size else null,
                                        "${stringResource(R.string.available)} ${line.available}",
                                    ).joinToString("  ·  "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (line.fromPending) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    else -> {
                        chosenLine?.let { line ->
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(line.productName.replaceFirstChar { it.uppercase() }.ifEmpty { "—" }, fontWeight = FontWeight.Bold)
                                    val size = if (line.sizeLength != null && line.sizeWidth != null)
                                        "${fmtD(line.sizeLength)} x ${fmtD(line.sizeWidth)} ft" else ""
                                    Text(
                                        listOfNotNull(
                                            line.thicknessMm?.let { "${stringResource(R.string.thickness_mm)} $it" },
                                            if (size.isNotEmpty()) size else null,
                                            "${stringResource(R.string.available)} ${line.available}",
                                            "${stringResource(R.string.production_date)} ${displayDate(line.productionDate)}",
                                        ).joinToString("  ·  "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        BigNumberField(stringResource(R.string.pull_qty), qty.toIntOrNull() ?: 0, onChange = { qty = if (it <= 0) "" else it.toString() })
                        OutlinedTextField(
                            value = lotNo,
                            onValueChange = { lotNo = it },
                            label = { Text(stringResource(R.string.lot_no_optional)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                        error?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (step == 3) {
                BigButton(
                    text = stringResource(R.string.save_entry),
                    onClick = {
                        val line = chosenLine
                        val q = qty.toIntOrNull()
                        if (line == null || q == null || q <= 0 || q > line.available) {
                            error = context.getString(R.string.err_pull_qty)
                        } else {
                            viewModel.addBatch(
                                entryClientId, null, line.productName, line.thicknessMm,
                                line.sizeLength, line.sizeWidth, line.productionDate, q,
                                lotNo = lotNo.trim().takeIf { it.isNotEmpty() },
                                pullSource = if (line.fromPending) "pending" else null,
                            ) { err ->
                                if (err == null) onSaved() else error = err
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
                )
            }
        }
    }
}

/** Full-screen form: first and final checking report for one batch. */
@Composable
private fun BatchFormCard(
    batch: FinishingBatch,
    viewModel: AppViewModel,
    onClose: () -> Unit,
    onSaved: () -> Unit,
) {
    val context = LocalContext.current
    var bocket by remember(batch.clientId) { mutableStateOf(batch.bocketPcs?.let { if (it == 0) "" else it.toString() } ?: "") }
    var thickness by remember(batch.clientId) { mutableStateOf(batch.checkThickness ?: "") }
    var repairing by remember(batch.clientId) { mutableStateOf(batch.repairingB?.let { if (it == 0) "" else it.toString() } ?: "") }
    var lotNo by remember(batch.clientId) { mutableStateOf(batch.lotNo ?: "") }
    var notesVal by remember(batch.clientId) { mutableStateOf(batch.notes ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    // First check: pending = Pulled − Bocket. Final check: Ready = Pending − Repairing (B).
    val pendingAuto = batch.qtyPulled - (bocket.toIntOrNull() ?: 0)
    val readyAuto = pendingAuto - (repairing.toIntOrNull() ?: 0)
    val pendingShown = pendingAuto.coerceAtLeast(0).toString()
    val readyShown = readyAuto.coerceAtLeast(0).toString()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.checking_reports),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "#${batch.productName.replaceFirstChar { it.uppercase() }}  ·  ${stringResource(R.string.pulled)} ${batch.qtyPulled}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(R.string.first_checking),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                HpField(stringResource(R.string.bocket_pcs), bocket, { bocket = it }, Modifier.fillMaxWidth(), number = true)
                HpField(stringResource(R.string.check_thickness), thickness, { thickness = it }, Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = pendingShown,
                    onValueChange = {},
                    label = { Text(stringResource(R.string.pending_process)) },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                Text(
                    stringResource(R.string.pending_auto_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.final_checking),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                HpField(stringResource(R.string.repairing_b), repairing, { repairing = it }, Modifier.fillMaxWidth(), number = true)
                OutlinedTextField(
                    value = readyShown,
                    onValueChange = {},
                    label = { Text(stringResource(R.string.ready_dispatch)) },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                )
                HpField(stringResource(R.string.lot_no), lotNo, { lotNo = it }, Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = notesVal,
                    onValueChange = { notesVal = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    minLines = 1,
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            BigButton(
                text = stringResource(R.string.save_entry),
                onClick = {
                    val rep = repairing.toIntOrNull() ?: 0
                    if (rep > pendingAuto.coerceAtLeast(0)) {
                        error = context.getString(R.string.err_repairing_range)
                    } else viewModel.updateBatch(
                        batch.clientId,
                        bocket.toIntOrNull(),
                        thickness.trim().takeIf { it.isNotEmpty() },
                        pendingAuto.coerceAtLeast(0),
                        readyAuto.coerceAtLeast(0),
                        rep,
                        lotNo = lotNo.trim().takeIf { it.isNotEmpty() },
                        notes = notesVal.trim().takeIf { it.isNotEmpty() },
                    ) { err ->
                        if (err == null) onSaved() else error = err
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}

/** One lot + quantity line of a multi-lot dispatch. */
private class DispatchLine(lotNo: String = "", qty: String = "") {
    var lotNo by mutableStateOf(lotNo)
    var qty by mutableStateOf(qty)
}

/** Product selector: tap to pick from the factory catalog in a full-screen list. */
@Composable
private fun ProductField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    catalog: List<Pair<String, List<Product>>>,
    modifier: Modifier = Modifier,
) {
    var showPicker by remember { mutableStateOf(false) }
    Card(
        onClick = { showPicker = true },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    value.ifEmpty { stringResource(R.string.select_product) },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
            }
            Icon(
                Icons.Filled.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
    if (showPicker) {
        Dialog(onDismissRequest = { showPicker = false }) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f),
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            stringResource(R.string.select_product),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { showPicker = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                    ) {
                        catalog.forEach { (cat, products) ->
                            Text(
                                cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                            )
                            products.forEach { p ->
                                val selected = p.name.equals(value, ignoreCase = true)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onChange(p.name)
                                            showPicker = false
                                        }
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                            else Color.Transparent
                                        )
                                        .padding(horizontal = 20.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        p.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Small labeled single-line field used in the Hot Press lot form. */
@Composable
private fun HpField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    number: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text),
    )
}

/** End-of-shift consumables chart summary for a Hot Press entry. */
@Composable
private fun ConsumablesChartCard(entry: ProductionEntry, canEdit: Boolean, onEdit: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.production_chart),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (canEdit) {
                    TextButton(onClick = onEdit, modifier = Modifier.height(40.dp)) {
                        Text(stringResource(R.string.edit_chart), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (entry.consumables.isEmpty()) {
                Text(
                    stringResource(R.string.chart_not_filled),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                CONSUMABLE_KEYS.forEach { key ->
                    val value = entry.consumables[key] ?: return@forEach
                    Row(Modifier.fillMaxWidth()) {
                        Text(
                            consumableLabels[key]?.let { stringResource(it) } ?: (CONSUMABLE_ENGLISH[key] ?: key),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            value,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

/** Consumables entry dialog; with finalizeAfter it saves the chart and locks the shift. */
@Composable
private fun ConsumablesChartDialog(
    entry: ProductionEntry,
    viewModel: AppViewModel,
    finalizeAfter: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var values by remember { mutableStateOf(CONSUMABLE_KEYS.associateWith { entry.consumables[it] ?: "" }) }
    var error by remember { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.production_chart),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismiss, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    stringResource(R.string.chart_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CONSUMABLE_KEYS.forEach { key ->
                    HpField(
                        consumableLabels[key]?.let { stringResource(it) } ?: (CONSUMABLE_ENGLISH[key] ?: key),
                        values[key] ?: "",
                        { v -> values = values + (key to v) },
                        Modifier.fillMaxWidth(),
                        number = true,
                    )
                }
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
            BigButton(
                text = stringResource(if (finalizeAfter) R.string.save_finalize else R.string.save_entry),
                onClick = {
                    val cleaned = values.filterValues { it.isNotBlank() }
                    viewModel.saveConsumables(entry.clientId, cleaned) { err ->
                        if (err == null) {
                            if (finalizeAfter) {
                                viewModel.setEntryFinalized(entry.clientId, true) { e2 ->
                                    onDismiss()
                                    if (e2 == null) {
                                        Toast.makeText(context, context.getString(R.string.shift_finalized_toast), Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, e2, Toast.LENGTH_LONG).show()
                                    }
                                }
                            } else {
                                onDismiss()
                                Toast.makeText(context, context.getString(R.string.entry_saved), Toast.LENGTH_LONG).show()
                            }
                        } else {
                            error = err
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}
