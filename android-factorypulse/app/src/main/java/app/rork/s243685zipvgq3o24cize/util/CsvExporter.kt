package app.rork.s243685zipvgq3o24cize.util

import android.content.Context
import androidx.core.content.FileProvider
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_ENGLISH
import app.rork.s243685zipvgq3o24cize.data.CONSUMABLE_KEYS
import app.rork.s243685zipvgq3o24cize.data.Lot
import app.rork.s243685zipvgq3o24cize.data.ProductionEntry
import app.rork.s243685zipvgq3o24cize.data.ProductionItem
import java.io.File

object CsvExporter {

    fun buildCsv(
        entries: List<ProductionEntry>,
        departmentNames: Map<String, String>,
        lotCounts: Map<String, Int> = emptyMap(),
        lots: List<Lot> = emptyList(),
        items: List<ProductionItem> = emptyList(),
    ): String {
        val sb = StringBuilder()
        sb.append("Date,Department,Status,Lots,Target Qty,Produced Qty,Rejected Qty,Good Output,Downtime (min),Pending Qty,Efficiency %,Notes\r\n")
        for (e in entries) {
            val dept = departmentNames[e.departmentId] ?: ""
            sb.appendLine(
                listOf(
                    e.entryDate,
                    dept,
                    if (e.isOpen) "Open" else "Finalized",
                    (lotCounts[e.id] ?: 0).toString(),
                    e.targetQty.toString(),
                    e.producedQty.toString(),
                    e.rejectedQty.toString(),
                    e.goodQty.toString(),
                    e.downtimeMinutes.toString(),
                    e.pendingQty.toString(),
                    e.efficiency.toString(),
                    e.notes ?: "",
                ).joinToString(",") { escape(it) }
            )
        }

        // Hot Press lots: one row per lot with the press details.
        val hpEntries = entries.filter { e ->
            lots.any { it.entryId == e.id && it.sizeLength != null } || items.any { it.entryId == e.id }
        }
        if (hpEntries.isNotEmpty()) {
            sb.append("\r\n*HOT PRESS PRODUCTION*\r\n")
            sb.append("Date,Department,Lot No,Size (ft),Thickness (mm),Ply,Pcs,Sqft,Pressure,Temperature,In,Out,Product Name,Notes\r\n")
            for (e in hpEntries) {
                val dept = departmentNames[e.departmentId] ?: ""
                lots.filter { it.entryId == e.id }.forEach { l ->
                    val size = if (l.sizeLength != null && l.sizeWidth != null)
                        "${fmtD(l.sizeLength)}x${fmtD(l.sizeWidth)}" else ""
                    sb.appendLine(
                        listOf(
                            e.entryDate, dept, l.lotNumber, size,
                            l.thicknessMm?.toString() ?: "", l.ply ?: "", l.totalQty.toString(),
                            l.sqft?.let { String.format("%.2f", it) } ?: "",
                            l.pressure ?: "", l.temperature ?: "", l.inTime ?: "", l.outTime ?: "",
                            l.productName ?: "", l.notes ?: "",
                        ).joinToString(",") { escape(it) }
                    )
                }
            }
            sb.append("\r\n*END OF DAY PRODUCTION ITEMS*\r\n")
            sb.append("Date,Department,Sl. No,Size (ft),Thickness (mm),Ply,Pcs,Rejected,Sqft,Glue Line,N.A,Out,Product Name\r\n")
            for (e in hpEntries) {
                val dept = departmentNames[e.departmentId] ?: ""
                items.filter { it.entryId == e.id }
                    .sortedWith(compareBy<ProductionItem> { it.createdAt ?: "9999" }.thenBy { it.clientId })
                    .forEachIndexed { idx, item ->
                        val size = if (item.sizeLength != null && item.sizeWidth != null)
                            "${fmtD(item.sizeLength)}x${fmtD(item.sizeWidth)}" else ""
                        sb.appendLine(
                            listOf(
                                e.entryDate, dept, (idx + 1).toString(), size,
                                item.thicknessMm?.toString() ?: "", item.ply ?: "", item.pcs.toString(),
                                item.rejectedPcs.toString(),
                                item.sqft?.let { String.format("%.2f", it) } ?: "",
                                item.glueLine ?: "", item.naValue ?: "", item.outTime ?: "", item.productName ?: "",
                            ).joinToString(",") { escape(it) }
                        )
                    }
            }
            sb.append("\r\n*HOT PRESS PRODUCTION CHART*\r\n")
            sb.append("Date,Department,Item,Qty\r\n")
            for (e in entries) {
                if (e.consumables.isEmpty()) continue
                val dept = departmentNames[e.departmentId] ?: ""
                for (key in CONSUMABLE_KEYS) {
                    val qty = e.consumables[key] ?: continue
                    sb.appendLine(listOf(e.entryDate, dept, CONSUMABLE_ENGLISH[key] ?: key, qty).joinToString(",") { escape(it) })
                }
            }
        }
        return sb.toString()
    }

    private fun fmtD(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else String.format("%.2f", v)

    fun writeToCache(context: Context, csv: String): android.net.Uri {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "factorypulse_report.csv")
        file.writeText(csv)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun escape(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuoting) "\"" + value.replace("\"", "\"\"") + "\"" else value
    }
}
