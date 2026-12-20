package com.archstudio.free.domain.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.archstudio.free.domain.model.ProjectBlueprint
import java.io.File
import java.io.FileOutputStream

object PdfBlueprintExporter {

    fun exportToPdfFile(context: Context, project: ProjectBlueprint): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = project.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "blueprint" }
        val pdfFile = File(exportDir, "${safeName}_blueprint.pdf")

        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 42f
        val maxTextWidth = pageWidth - (margin * 2)

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val headingPaint = Paint().apply {
            color = Color.parseColor("#059669")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.5f
            typeface = Typeface.SANS_SERIF
            isAntiAlias = true
        }
        val codePaint = Paint().apply {
            color = Color.parseColor("#334155")
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }

        val lines = BlueprintGenerators.generatePrdMarkdown(project).lines()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin + 16f

        fun newPage() {
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            y = margin + 16f
        }

        fun drawWrapped(text: String, paint: Paint, lineSpacing: Float) {
            val words = text.split(" ")
            val currentLine = StringBuilder()
            for (word in words) {
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(candidate) > maxTextWidth && currentLine.isNotEmpty()) {
                    if (y > pageHeight - margin) newPage()
                    canvas.drawText(currentLine.toString(), margin, y, paint)
                    y += lineSpacing
                    currentLine.clear()
                    currentLine.append(word)
                } else {
                    if (currentLine.isNotEmpty()) currentLine.append(" ")
                    currentLine.append(word)
                }
            }
            if (currentLine.isNotEmpty()) {
                if (y > pageHeight - margin) newPage()
                canvas.drawText(currentLine.toString(), margin, y, paint)
                y += lineSpacing
            }
        }

        var inCode = false
        for (rawLine in lines) {
            val trimmed = rawLine.trim()
            if (trimmed.startsWith("```")) {
                inCode = !inCode
                y += 4f
                continue
            }
            if (inCode) {
                drawWrapped(rawLine, codePaint, 13f)
            } else if (trimmed.startsWith("# ")) {
                y += 4f
                drawWrapped(trimmed.removePrefix("# "), titlePaint, 24f)
                y += 4f
            } else if (trimmed.startsWith("## ") || trimmed.startsWith("### ")) {
                y += 8f
                drawWrapped(trimmed.trimStart('#', ' '), headingPaint, 18f)
            } else if (trimmed.isBlank()) {
                y += 6f
            } else {
                drawWrapped(trimmed.replace("**", ""), bodyPaint, 15f)
            }
        }

        document.finishPage(page)
        FileOutputStream(pdfFile).use { out -> document.writeTo(out) }
        document.close()
        return pdfFile
    }
}
