package app.rork.s243685zipvgq3o24cize.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/** Renders the report as an A4 PDF built from blocks (headings + tables). */
object PdfExporter {

    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36f
    private const val ROW_H = 20f

    sealed class Block {
        class Heading(val text: String) : Block()
        class Table(val headers: List<String>, val widths: FloatArray, val rows: List<List<String>>) : Block()
    }

    fun writeToCache(
        context: Context,
        title: String,
        subtitle: String,
        blocks: List<Block>,
    ): android.net.Uri {
        val doc = PdfDocument()
        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 18f
            color = Color.rgb(123, 30, 46)
        }
        val subPaint = Paint().apply {
            typeface = Typeface.SANS_SERIF
            textSize = 11f
            color = Color.DKGRAY
        }
        val headPaint = Paint().apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 10f
            color = Color.WHITE
        }
        val cellPaint = Paint().apply {
            typeface = Typeface.SANS_SERIF
            textSize = 10f
            color = Color.BLACK
        }
        val sectionPaint = Paint().apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 13f
            color = Color.rgb(123, 30, 46)
        }
        val headBg = Paint().apply { color = Color.rgb(123, 30, 46) }
        val stripeBg = Paint().apply { color = Color.rgb(245, 240, 241) }

        fun clip(text: String, width: Float): String {
            var t = text
            while (t.isNotEmpty() && cellPaint.measureText(t) > width - 4f) {
                t = t.dropLast(1)
            }
            return t
        }

        var pageNum = 0
        var page: PdfDocument.Page? = null
        var canvas: android.graphics.Canvas? = null
        var y = 0f
        var stripe = 0

        fun startPage() {
            page?.let { doc.finishPage(it) }
            pageNum += 1
            val p = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
            page = p
            canvas = p.canvas
            y = MARGIN + 6f
            canvas?.drawText(clip(title, PAGE_W - 2 * MARGIN), MARGIN, y, titlePaint)
            y += 16f
            canvas?.drawText("$subtitle  ·  Page $pageNum", MARGIN, y, subPaint)
            y += 14f
            stripe = 0
        }

        fun drawTableHeader(headers: List<String>, widths: FloatArray) {
            canvas?.drawRect(MARGIN, y, PAGE_W - MARGIN, y + ROW_H, headBg)
            var x = MARGIN
            for (i in headers.indices) {
                canvas?.drawText(headers[i], x + 3f, y + 14f, headPaint)
                x += widths.getOrElse(i) { 0f }
            }
            y += ROW_H
            stripe = 0
        }

        startPage()
        if (blocks.isEmpty()) {
            canvas?.drawText("No entries yet.", MARGIN, y + ROW_H, cellPaint)
        }
        for (block in blocks) {
            when (block) {
                is Block.Heading -> {
                    if (y + 30f > PAGE_H - MARGIN) startPage()
                    y += 8f
                    canvas?.drawText(clip(block.text, PAGE_W - 2 * MARGIN), MARGIN, y + 12f, sectionPaint)
                    y += 22f
                }
                is Block.Table -> {
                    if (y + ROW_H * 2 > PAGE_H - MARGIN) startPage()
                    drawTableHeader(block.headers, block.widths)
                    for (row in block.rows) {
                        if (y + ROW_H > PAGE_H - MARGIN) {
                            startPage()
                            drawTableHeader(block.headers, block.widths)
                        }
                        if (stripe % 2 == 1) {
                            canvas?.drawRect(MARGIN, y, PAGE_W - MARGIN, y + ROW_H, stripeBg)
                        }
                        var x = MARGIN
                        for (i in block.widths.indices) {
                            val value = row.getOrNull(i) ?: ""
                            canvas?.drawText(clip(value, block.widths[i]), x + 3f, y + 14f, cellPaint)
                            x += block.widths[i]
                        }
                        y += ROW_H
                        stripe += 1
                    }
                }
            }
        }
        page?.let { doc.finishPage(it) }

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "factorypulse_report.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
