package app.rork.s243685zipvgq3o24cize.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.FinalStockLine
import app.rork.s243685zipvgq3o24cize.data.ProcessLine
import app.rork.s243685zipvgq3o24cize.ui.AppViewModel
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.ui.components.SectionTitle
import java.time.Instant
import java.time.ZoneId

private fun fmtD(v: Double): String =
    if (v == v.toLong().toDouble()) v.toLong().toString() else String.format("%.1f", v)

private fun fmtSize(l: Double?, w: Double?): String =
    if (l != null && w != null) "${fmtD(l)} x ${fmtD(w)} ft" else ""

private fun title(p: String, t: Int?, l: Double?, w: Double?): String =
    listOfNotNull(
        p.replaceFirstChar { it.uppercase() }.ifEmpty { null },
        t?.let { "$it mm" },
        fmtSize(l, w).ifEmpty { null },
    ).joinToString("  ·  ").ifEmpty { "—" }

/** Inventory for everyone: ready finished goods first, then pieces waiting for processing. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryTab(state: UiState, viewModel: AppViewModel, onPreviewActive: (Boolean) -> Unit) {
    val context = LocalContext.current
    val dispatch = remember(state.batches, state.dispatches) { state.finalInventory().filter { it.ready > 0 } }
    val processing = remember(state.batches) { state.processingStock() }
    val dispatched = remember(state.dispatches) { state.dispatchedStock() }
    var showDatePicker by remember { mutableStateOf(false) }
    var showPreview by remember { mutableStateOf(false) }
    var reportDate by remember { mutableStateOf<String?>(null) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        reportDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                            .format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.save_entry)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showPreview) {
        val d = reportDate
        if (d == null) {
            showPreview = false
        } else {
            ReportPreviewScreen(
                title = state.factory?.name ?: "FactoryPulse",
                subtitle = "Inventory as of $d",
                blocks = remember(d) { viewModel.inventoryPreviewBlocks(d) },
                onShare = {
                    val uri = viewModel.shareInventoryPdf(d)
                    if (uri != null) shareFile(context, uri)
                },
                onClose = { showPreview = false },
            )
            return
        }
    }

    LaunchedEffect(showPreview) { onPreviewActive(showPreview) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                stringResource(R.string.tab_inventory),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        }

        item {
            Card(shape = MaterialTheme.shapes.large) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        stringResource(R.string.inventory_report),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        stringResource(R.string.inventory_report_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    androidx.compose.foundation.layout.Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text(
                            reportDate ?: stringResource(R.string.inventory_report_nodate),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { showDatePicker = true }, modifier = Modifier.height(44.dp)) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                            Text(stringResource(R.string.pick_date))
                        }
                    }
                    BigButton(
                        text = stringResource(R.string.generate_report),
                        onClick = {
                            val d = reportDate
                            if (d == null) showDatePicker = true else showPreview = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item { SectionTitle(stringResource(R.string.ready_for_dispatch)) }
        item {
            Text(
                stringResource(R.string.inventory_dispatch_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (dispatch.isEmpty()) {
            item { EmptyNote(stringResource(R.string.inventory_empty_dispatch)) }
        } else {
            item { StockCard(lines = dispatch.sumOf { it.ready }, rows = dispatch.map { StockRow(title(it.productName, it.thicknessMm, it.sizeLength, it.sizeWidth), "${it.ready} pcs") }) }
        }

        item { androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp)) }
        item { SectionTitle(stringResource(R.string.dispatched_title)) }
        item {
            Text(
                stringResource(R.string.inventory_dispatched_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (dispatched.isEmpty()) {
            item { EmptyNote(stringResource(R.string.inventory_empty_dispatched)) }
        } else {
            item { StockCard(lines = dispatched.sumOf { it.qty }, rows = dispatched.map { StockRow(title(it.productName, it.thicknessMm, it.sizeLength, it.sizeWidth), "${it.qty} pcs") }) }
        }

        item { androidx.compose.foundation.layout.Spacer(Modifier.height(4.dp)) }
        item { SectionTitle(stringResource(R.string.ready_for_processing)) }
        item {
            Text(
                stringResource(R.string.inventory_processing_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (processing.isEmpty()) {
            item { EmptyNote(stringResource(R.string.inventory_empty_processing)) }
        } else {
            item { StockCard(lines = processing.sumOf { it.pending }, rows = processing.map { StockRow(title(it.productName, it.thicknessMm, it.sizeLength, it.sizeWidth), "${it.pending} pcs") }) }
        }
    }
}

private data class StockRow(val title: String, val qty: String)

@Composable
private fun StockCard(lines: Int, rows: List<StockRow>) {
    Card(shape = MaterialTheme.shapes.large) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "$lines pcs",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            rows.forEach { row ->
                androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth()) {
                    Text(
                        row.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        row.qty,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyNote(text: String) {
    Card(shape = MaterialTheme.shapes.large) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(18.dp),
        )
    }
}

private fun shareFile(context: android.content.Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "FactoryPulse Inventory Report")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
