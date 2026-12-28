package app.rork.s243685zipvgq3o24cize.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.rork.s243685zipvgq3o24cize.R
import app.rork.s243685zipvgq3o24cize.ui.components.BigButton
import app.rork.s243685zipvgq3o24cize.util.PdfExporter

/** Full-screen preview of a report before it is exported as a PDF. */
@Composable
fun ReportPreviewScreen(
    title: String,
    subtitle: String,
    blocks: List<PdfExporter.Block>,
    onShare: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Text(
                    stringResource(R.string.report_preview),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.cancel), fontWeight = FontWeight.SemiBold)
                }
            }
            if (blocks.isEmpty()) {
                Text(
                    stringResource(R.string.report_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                blocks.forEach { block ->
                    when (block) {
                        is PdfExporter.Block.Heading -> Text(
                            block.text,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                        is PdfExporter.Block.Table -> BlockTable(block)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            BigButton(
                text = stringResource(R.string.share_pdf),
                onClick = onShare,
                modifier = Modifier.fillMaxWidth().padding(16.dp).navigationBarsPadding(),
            )
        }
    }
}

@Composable
private fun BlockTable(table: PdfExporter.Block.Table) {
    val cols = table.headers.size
    val colChars = List(cols) { i ->
        var m = table.headers[i].length
        for (r in table.rows) m = maxOf(m, (r.getOrNull(i) ?: "").length)
        table.totals?.let { m = maxOf(m, (it.getOrNull(i) ?: "").length) }
        m
    }
    val cellWidth = { len: Int -> (len * 7 + 14).coerceAtLeast(34).dp }
    val line = 1.dp
    val border = MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .border(line, border, MaterialTheme.shapes.small),
    ) {
        Row(Modifier.background(MaterialTheme.colorScheme.primary)) {
            table.headers.forEachIndexed { i, h ->
                Text(
                    h,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.width(cellWidth(colChars[i])).padding(horizontal = 6.dp, vertical = 7.dp),
                )
            }
        }
        table.rows.forEachIndexed { ri, row ->
            Row(
                Modifier.background(
                    if (ri % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else Color.Transparent
                )
            ) {
                row.forEachIndexed { i, cell ->
                    Text(
                        cell,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        modifier = Modifier.width(cellWidth(colChars.getOrElse(i) { 3 })).padding(horizontal = 6.dp, vertical = 7.dp),
                    )
                }
            }
        }
        table.totals?.let { totals ->
            Row(Modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
                totals.forEachIndexed { i, cell ->
                    Text(
                        cell,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.width(cellWidth(colChars.getOrElse(i) { 3 })).padding(horizontal = 6.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }
}
