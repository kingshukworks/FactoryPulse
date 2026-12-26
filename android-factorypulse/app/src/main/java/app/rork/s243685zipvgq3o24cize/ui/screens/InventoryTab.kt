package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.data.FinalStockLine
import app.rork.s243685zipvgq3o24cize.data.ProcessLine
import app.rork.s243685zipvgq3o24cize.ui.UiState
import app.rork.s243685zipvgq3o24cize.ui.components.SectionTitle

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
@Composable
fun InventoryTab(state: UiState) {
    val dispatch = remember(state.batches, state.dispatches) { state.finalInventory().filter { it.ready > 0 } }
    val processing = remember(state.batches) { state.processingStock() }
    val dispatched = remember(state.dispatches) { state.dispatchedStock() }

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
