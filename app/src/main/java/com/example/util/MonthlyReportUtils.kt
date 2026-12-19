package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.BillType
import com.example.data.model.Invoice
import com.example.data.model.UserProfile
import com.example.data.model.round2
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class GstSlabSummary(
    val gstPercent: Int,
    val invoiceCount: Int,
    val taxableAmount: Double,
    val gstAmount: Double,
    val totalAmount: Double
)

data class MonthlyCaReportData(
    val monthKey: String,
    val invoiceCount: Int,
    val totalSales: Double,
    val totalPaid: Double,
    val totalPendingUdhaar: Double,
    val gstBreakup: List<GstSlabSummary>,
    val invoices: List<Invoice>
)

object MonthlyReportUtils {

    fun buildReportData(monthKey: String, allInvoices: List<Invoice>): MonthlyCaReportData {
        val monthInvoices = allInvoices
            .filter { it.monthKey == monthKey }
            .sortedBy { it.dateKey + it.billNumber }

        val totalSales = round2(monthInvoices.sumOf { it.grandTotal })
        val totalPaid = round2(monthInvoices.sumOf { it.effectivePaidAmount })
        val totalPending = round2(monthInvoices.sumOf { it.effectiveRemainingAmount })

        val slabs = listOf(0, 5, 12, 18).map { slab ->
            val slabInvoices = monthInvoices.filter { it.gstPercent == slab }
            val taxable = round2(slabInvoices.sumOf { (it.subtotal - it.discountAmount).coerceAtLeast(0.0) })
            val gstAmt = round2(slabInvoices.sumOf { it.gstAmount })
            val total = round2(slabInvoices.sumOf { it.grandTotal })
            GstSlabSummary(
                gstPercent = slab,
                invoiceCount = slabInvoices.size,
                taxableAmount = taxable,
                gstAmount = gstAmt,
                totalAmount = total
            )
        }

        return MonthlyCaReportData(
            monthKey = monthKey,
            invoiceCount = monthInvoices.size,
            totalSales = totalSales,
            totalPaid = totalPaid,
            totalPendingUdhaar = totalPending,
            gstBreakup = slabs,
            invoices = monthInvoices
        )
    }

    fun generateCsvReport(
        context: Context,
        profile: UserProfile?,
        report: MonthlyCaReportData
    ): File {
        val outDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(outDir, "HIP_CA_Report_${report.monthKey}.csv")

        val sb = StringBuilder()
        val shopName = profile?.shopName?.ifBlank { "HIP Shop" } ?: "HIP Shop"
        val gstNo = profile?.gstNumber.orEmpty()

        sb.appendLine("HIP Monthly CA / GST Report,${csvCell(report.monthKey)}")
        sb.appendLine("Shop Name,${csvCell(shopName)}")
        if (gstNo.isNotBlank()) {
            sb.appendLine("GSTIN,${csvCell(gstNo)}")
        }
        sb.appendLine()
        sb.appendLine("Summary Metric,Amount (INR)")
        sb.appendLine("Total Bills,${report.invoiceCount}")
        sb.appendLine("Total Sales,${formatNum(report.totalSales)}")
        sb.appendLine("Paid Amount (Jama),${formatNum(report.totalPaid)}")
        sb.appendLine("Pending Udhaar (Balance),${formatNum(report.totalPendingUdhaar)}")
        sb.appendLine()
        sb.appendLine("GST Slab Breakup,Bills,Taxable Amount,GST Amount,Total Amount")
        report.gstBreakup.forEach { row ->
            sb.appendLine(
                "${row.gstPercent}%,${row.invoiceCount},${formatNum(row.taxableAmount)},${formatNum(row.gstAmount)},${formatNum(row.totalAmount)}"
            )
        }
        sb.appendLine()
        sb.appendLine("Bill No,Date,Type,Customer,Phone,Subtotal,Discount,GST %,GST Amt,Grand Total,Paid,Pending Balance,Status")
        report.invoices.forEach { inv ->
            val typeLabel = if (BillType.fromCode(inv.billType) == BillType.TAX_INVOICE) "TAX INVOICE" else "ESTIMATE"
            sb.appendLine(
                listOf(
                    csvCell(inv.billNumber),
                    csvCell(inv.dateKey),
                    csvCell(typeLabel),
                    csvCell(inv.customerName),
                    csvCell(inv.customerPhone),
                    formatNum(inv.subtotal),
                    formatNum(inv.discountAmount),
                    "${inv.gstPercent}%",
                    formatNum(inv.gstAmount),
                    formatNum(inv.grandTotal),
                    formatNum(inv.effectivePaidAmount),
                    formatNum(inv.effectiveRemainingAmount),
                    csvCell(inv.paymentStatus)
                ).joinToString(",")
            )
        }

        file.writeText(sb.toString(), Charsets.UTF_8)
        return file
    }

    fun generatePdfReport(
        context: Context,
        profile: UserProfile?,
        report: MonthlyCaReportData
    ): File {
        val outDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(outDir, "HIP_CA_Report_${report.monthKey}.pdf")

        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - margin * 2

        val primaryColor = Color.rgb(30, 58, 138)
        val emeraldColor = Color.rgb(5, 150, 105)
        val amberColor = Color.rgb(180, 83, 9)
        val inkColor = Color.rgb(15, 23, 42)
        val mutedColor = Color.rgb(71, 85, 105)
        val borderColor = Color.rgb(203, 213, 225)
        val softBg = Color.rgb(241, 245, 249)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(219, 234, 254)
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColor
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 9.5f
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 8.5f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            strokeWidth = 1f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        // Header banner
        fillPaint.color = primaryColor
        canvas.drawRoundRect(RectF(margin, 28f, pageWidth - margin, 92f), 10f, 10f, fillPaint)
        val shopName = profile?.shopName?.ifBlank { "HIP Business" } ?: "HIP Business"
        canvas.drawText(shopName, margin + 16f, 54f, titlePaint)
        val gstLine = profile?.gstNumber?.takeIf { it.isNotBlank() }?.let { "GSTIN: $it  |  " }.orEmpty()
        canvas.drawText("${gstLine}Monthly CA / GST Summary: ${report.monthKey}", margin + 16f, 74f, subtitlePaint)

        var y = 114f

        // 3 KPI Summary boxes
        val cardGap = 10f
        val cardWidth = (contentWidth - cardGap * 2) / 3f
        val kpis = listOf(
            Triple("TOTAL SALES (${report.invoiceCount} BILLS)", "Rs. ${formatNum(report.totalSales)}", primaryColor),
            Triple("PAID AMOUNT (JAMA)", "Rs. ${formatNum(report.totalPaid)}", emeraldColor),
            Triple("PENDING UDHAAR", "Rs. ${formatNum(report.totalPendingUdhaar)}", amberColor)
        )
        kpis.forEachIndexed { idx, (label, value, accent) ->
            val left = margin + idx * (cardWidth + cardGap)
            fillPaint.color = softBg
            canvas.drawRoundRect(RectF(left, y, left + cardWidth, y + 54f), 8f, 8f, fillPaint)
            fillPaint.color = accent
            canvas.drawRoundRect(RectF(left, y, left + 4f, y + 54f), 4f, 4f, fillPaint)
            canvas.drawText(label, left + 12f, y + 20f, mutedPaint)
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(value, left + 12f, y + 40f, valPaint)
        }
        y += 74f

        // GST Slab Breakup table
        canvas.drawText("GST SLAB BREAKUP (0%, 5%, 12%, 18%)", margin, y, sectionPaint)
        y += 10f
        fillPaint.color = primaryColor
        canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
        val hdrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("GST Slab", margin + 8f, y + 13.5f, hdrPaint)
        canvas.drawText("Bills", margin + 120f, y + 13.5f, hdrPaint)
        canvas.drawText("Taxable (Rs.)", margin + 200f, y + 13.5f, hdrPaint)
        canvas.drawText("GST Amt (Rs.)", margin + 320f, y + 13.5f, hdrPaint)
        canvas.drawText("Total (Rs.)", margin + 430f, y + 13.5f, hdrPaint)
        y += 20f

        report.gstBreakup.forEachIndexed { idx, row ->
            fillPaint.color = if (idx % 2 == 0) Color.WHITE else softBg
            canvas.drawRect(margin, y, pageWidth - margin, y + 19f, fillPaint)
            canvas.drawText("${row.gstPercent}%", margin + 8f, y + 13f, boldBodyPaint)
            canvas.drawText(row.invoiceCount.toString(), margin + 120f, y + 13f, bodyPaint)
            canvas.drawText(formatNum(row.taxableAmount), margin + 200f, y + 13f, bodyPaint)
            canvas.drawText(formatNum(row.gstAmount), margin + 320f, y + 13f, bodyPaint)
            canvas.drawText(formatNum(row.totalAmount), margin + 430f, y + 13f, boldBodyPaint)
            canvas.drawLine(margin, y + 19f, pageWidth - margin, y + 19f, linePaint)
            y += 19f
        }
        y += 22f

        // Invoice Register
        fun drawRegisterHeader() {
            canvas.drawText("INVOICE REGISTER (${report.monthKey})", margin, y, sectionPaint)
            y += 10f
            fillPaint.color = primaryColor
            canvas.drawRect(margin, y, pageWidth - margin, y + 20f, fillPaint)
            canvas.drawText("Bill No", margin + 6f, y + 13.5f, hdrPaint)
            canvas.drawText("Date", margin + 90f, y + 13.5f, hdrPaint)
            canvas.drawText("Customer", margin + 152f, y + 13.5f, hdrPaint)
            canvas.drawText("GST", margin + 286f, y + 13.5f, hdrPaint)
            canvas.drawText("Total", margin + 332f, y + 13.5f, hdrPaint)
            canvas.drawText("Paid", margin + 402f, y + 13.5f, hdrPaint)
            canvas.drawText("Balance", margin + 464f, y + 13.5f, hdrPaint)
            y += 20f
        }

        drawRegisterHeader()

        report.invoices.forEachIndexed { idx, inv ->
            if (y > pageHeight - 54f) {
                pdf.finishPage(page)
                pageNum += 1
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 40f
                drawRegisterHeader()
            }
            fillPaint.color = if (idx % 2 == 0) Color.WHITE else softBg
            canvas.drawRect(margin, y, pageWidth - margin, y + 18f, fillPaint)
            canvas.drawText(inv.billNumber.take(14), margin + 6f, y + 12.5f, bodyPaint)
            canvas.drawText(inv.dateKey.takeLast(8), margin + 90f, y + 12.5f, bodyPaint)
            canvas.drawText(inv.customerName.take(20), margin + 152f, y + 12.5f, bodyPaint)
            canvas.drawText("${inv.gstPercent}%", margin + 286f, y + 12.5f, bodyPaint)
            canvas.drawText(formatNum(inv.grandTotal), margin + 332f, y + 12.5f, bodyPaint)
            canvas.drawText(formatNum(inv.effectivePaidAmount), margin + 402f, y + 12.5f, bodyPaint)
            canvas.drawText(formatNum(inv.effectiveRemainingAmount), margin + 464f, y + 12.5f, boldBodyPaint)
            canvas.drawLine(margin, y + 18f, pageWidth - margin, y + 18f, linePaint)
            y += 18f
        }

        canvas.drawText(
            "Generated by HIP: Voice Bill & UPI Maker  •  Page $pageNum",
            margin,
            pageHeight - 20f,
            mutedPaint
        )
        pdf.finishPage(page)

        FileOutputStream(file).use { out ->
            pdf.writeTo(out)
        }
        pdf.close()
        return file
    }

    fun shareReportFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    private fun csvCell(raw: String): String {
        val escaped = raw.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun formatNum(value: Double): String = String.format(Locale.US, "%.2f", value)
}
