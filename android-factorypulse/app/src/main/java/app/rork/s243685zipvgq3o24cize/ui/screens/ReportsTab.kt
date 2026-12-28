package app.rork.s243685zipvgq3o24cize.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.components.DemoBadge
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun ReportsTab(state: UiState, viewModel: AppViewModel, onOpenEntry: (String) -> Unit, onPreviewActive: (Boolean) -> Unit) {
    val context = LocalContext.current
    var period by rememberSaveable { mutableStateOf("today") }
    var pickedDept by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var customFrom by rememberSaveable { mutableStateOf<String?>(null) }
    var customTo by rememberSaveable { mutableStateOf<String?>(null) }
    var showRangePicker by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showPdfPreview by remember { mutableStateOf(false) }

    val today = LocalDate.now()
    fun parseOrNull(raw: String?): LocalDate? = raw?.let { r -> runCatching { LocalDate.parse(r) }.getOrNull() }
    val (from, to) = when (period) {
        "week" -> today.minusDays(6) to today
        "month" -> today.minusDays(29) to today
        "custom" -> {
            val f = parseOrNull(customFrom) ?: today
            f to (parseOrNull(customTo) ?: f)
        }
        else -> LocalDate.parse(selectedDate) to LocalDate.parse(selectedDate)
    }
    val fromIso = from.format(DateTimeFormatter.ISO_LOCAL_DATE)
    val toIso = to.format(DateTimeFormatter.ISO_LOCAL_DATE)

    val effectiveDept = pickedDept ?: state.allowedDepartments.singleOrNull()?.id
    val deptNames = state.departments.associate { it.id to it.name }
    val deptLabel = effectiveDept?.let { deptNames[it] } ?: stringResource(R.string.all_departments)
    val rangeLabel = if (fromIso == toIso) displayDate(fromIso) else "${displayDate(fromIso)} – ${displayDate(toIso)}"

    val filtered = viewModel.filteredEntries(effectiveDept, fromIso, toIso)
    val grouped = filtered.groupBy { it.entryDate }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri: Uri? ->
        if (uri != null) {
            val ok = viewModel.writeCsvTo(uri, filtered)
            Toast.makeText(
                context,
                context.getString(if (ok) R.string.entry_saved else R.string.err_generic),
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            FilterBar(
                period = period,
                onPeriodChange = { period = it },
                deptId = effectiveDept,
                onDeptChange = { pickedDept = it },
                departments = state.allowedDepartments,
                showCustom = true,
            )
        }
        if (period == "custom" && customFrom == null) {
            item {
                BigButton(
                    text = stringResource(R.string.select_date_range),
                    onClick = { showRangePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        item {
            Text(
                "$deptLabel · $rangeLabel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton(
                    text = stringResource(R.string.export_csv),
                    onClick = {
                        val tag = effectiveDept?.takeIf { it.isNotEmpty() }?.replace("-", "")?.takeLast(6) ?: "all"
                        exportLauncher.launch("factorypulse_report_${tag}_$fromIso.csv")
                    },
                    modifier = Modifier.weight(1f),
                )
                BigButton(
                    text = stringResource(R.string.share_report),
                    onClick = { showShareDialog = true },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        if (state.pendingIds.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        Icons.Outlined.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        "${state.pendingIds.size} × ${stringResource(R.string.pending_sync)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Card(shape = MaterialTheme.shapes.medium) {
                    Text(
                        stringResource(R.string.no_entries),
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        grouped.forEach { (date, entries) ->
            item(key = "header-$date") {
                Text(
                    displayDate(date),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            items(entries, key = { it.clientId.ifEmpty { it.id ?: it.hashCode().toString() } }) { entry ->
                EntryRow(
                    entry = entry,
                    deptName = deptNames[entry.departmentId] ?: "",
                    isPending = entry.clientId in state.pendingIds,
                    showDate = false,
                    onClick = { onOpenEntry(entry.clientId) },
                )
            }
        }
    }

    if (showRangePicker) {
        val rangeState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = rangeState.selectedStartDateMillis
                        if (start != null) {
                            customFrom = Instant.ofEpochMilli(start).atZone(ZoneId.systemDefault())
                                .toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                            customTo = rangeState.selectedEndDateMillis?.let { end ->
                                Instant.ofEpochMilli(end).atZone(ZoneId.systemDefault())
                                    .toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE)
                            }
                            period = "custom"
                        }
                        showRangePicker = false
                    },
                    enabled = rangeState.selectedStartDateMillis != null,
                ) {
                    Text(stringResource(R.string.save_entry), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        ) {
            DateRangePicker(state = rangeState, showModeToggle = false)
        }
    }

    if (showShareDialog) {
        ShareFormatDialog(
            onDismiss = { showShareDialog = false },
            onShareCsv = {
                showShareDialog = false
                val uri = viewModel.shareCsv(filtered)
                if (uri != null) shareFile(context, uri, "text/csv")
                else Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show()
            },
            onSharePdf = {
                showShareDialog = false
                showPdfPreview = true
            },
        )
    }

    if (showPdfPreview) {
        ReportPreviewScreen(
            title = state.factory?.name ?: "FactoryPulse",
            subtitle = "$deptLabel · $rangeLabel",
            blocks = remember(showPdfPreview) { viewModel.reportPreviewBlocks(filtered) },
            onShare = {
                val uri = viewModel.sharePdf(filtered, "$deptLabel · $rangeLabel")
                if (uri != null) shareFile(context, uri, "application/pdf")
                else Toast.makeText(context, context.getString(R.string.share_failed), Toast.LENGTH_SHORT).show()
            },
            onClose = { showPdfPreview = false },
        )
        return
    }

    LaunchedEffect(showPdfPreview) { onPreviewActive(showPdfPreview) }
}

private fun shareFile(context: Context, uri: Uri, mime: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "FactoryPulse Report")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

@Composable
private fun ShareFormatDialog(onDismiss: () -> Unit, onShareCsv: () -> Unit, onSharePdf: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.share_as), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton(text = stringResource(R.string.share_csv), onClick = onShareCsv, modifier = Modifier.fillMaxWidth())
                BigButton(text = stringResource(R.string.share_pdf), onClick = onSharePdf, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EntryRow(
    entry: ProductionEntry,
    deptName: String,
    isPending: Boolean,
    showDate: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Card(
        onClick = onClick ?: {},
        enabled = onClick != null,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            deptName.ifEmpty { "—" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (entry.isDemo) DemoBadge()
                        Text(
                            stringResource(if (entry.isOpen) R.string.status_open else R.string.status_finalized),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.isOpen) Color(0xFFC77700) else Color(0xFF2E7D32),
                        )
                    }
                    if (entry.lotNumber.isNotEmpty() || showDate) {
                        val parts = buildList {
                            if (entry.lotNumber.isNotEmpty()) add(entry.lotNumber)
                            if (showDate) add(displayDate(entry.entryDate))
                        }
                        Text(
                            parts.joinToString("  ·  "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${entry.producedQty}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        "${stringResource(R.string.rejections)} ${entry.rejectedQty}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SmallStat(Icons.Outlined.Flag, "${stringResource(R.string.target)} ${entry.targetQty}")
                SmallStat(Icons.Outlined.Timer, "${entry.downtimeMinutes}m")
                SmallStat(Icons.Outlined.HourglassTop, "${stringResource(R.string.pending)} ${entry.pendingQty}")
                if (isPending) {
                    Text(
                        stringResource(R.string.pending_sync),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallStat(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
