package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.AppLanguage
import com.example.model.ChecklistState
import com.example.model.LedgerEntry
import com.example.model.LedgerType
import com.example.model.Property
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun generateAndShareInspectionPdf(
        context: Context,
        property: Property,
        lang: AppLanguage
    ): Result<String> = runCatching {
        val insp = property.latestInspection
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#1B4D3E")
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#19211E")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#2B312E")
            textSize = 11f
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#646B67")
            textSize = 10f
        }

        var y = 42f
        canvas.drawText("ZCaretaker — 1-Minute Monthly Inspection Report", 40f, y, titlePaint)
        y += 18f
        canvas.drawText("Your Property. Our Responsibility. (Prototype Report)", 40f, y, mutedPaint)
        y += 22f

        canvas.drawText("1. Overall Property Condition: ${insp.overallCondition.name}", 40f, y, headerPaint)
        y += 16f
        canvas.drawText("Property: ${property.nameEn} (${property.locationEn})", 40f, y, bodyPaint)
        y += 15f
        canvas.drawText("2. Inspection Date: ${insp.timestampLabel}  |  Caretaker: ${insp.caretakerName}", 40f, y, bodyPaint)
        y += 14f
        val gpsText = if (insp.gpsConsentGranted) insp.gpsLocation else "Location not recorded (consent not given)"
        canvas.drawText("Location Note: $gpsText", 40f, y, mutedPaint)
        y += 22f

        canvas.drawText("3. 9-Point Checklist Results", 40f, y, headerPaint)
        y += 16f
        for (item in insp.checklist) {
            val statusStr = when (item.state) {
                ChecklistState.GOOD -> "[GOOD]"
                ChecklistState.NEEDS_ATTENTION -> "[NEEDS ATTENTION]"
                ChecklistState.URGENT -> "[URGENT]"
                ChecklistState.NOT_CHECKED -> "[NOT CHECKED]"
            }
            val notePart = if (item.note.isNotBlank()) " — ${item.note}" else ""
            canvas.drawText("$statusStr  ${item.titleEn}$notePart", 44f, y, bodyPaint)
            y += 15f
        }

        y += 10f
        canvas.drawText("4. Important Observations", 40f, y, headerPaint)
        y += 15f
        y = drawWrapped(canvas, insp.observationsEn, 40f, y, bodyPaint)

        y += 6f
        canvas.drawText("5. Photographic & Video Evidence", 40f, y, headerPaint)
        y += 15f
        val evidence = "Photos attached: ${insp.photos.size}   |   Walkthrough video: ${if (insp.hasWalkthroughVideo) "${insp.videoDurationSec}s attached" else "None"}"
        canvas.drawText(evidence, 40f, y, bodyPaint)
        y += 18f

        canvas.drawText("6. Maintenance Recommendations", 40f, y, headerPaint)
        y += 15f
        y = drawWrapped(canvas, insp.recommendationsEn, 40f, y, bodyPaint)

        y += 6f
        canvas.drawText("7. Urgent Issues", 40f, y, headerPaint)
        y += 15f
        y = drawWrapped(canvas, insp.urgentIssuesEn, 40f, y, bodyPaint)

        y += 6f
        canvas.drawText("8. Caretaker Remarks", 40f, y, headerPaint)
        y += 15f
        drawWrapped(canvas, insp.caretakerRemarksEn, 40f, y, bodyPaint)

        doc.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "ZCaretaker_Inspection_${property.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        shareFile(context, file, "application/pdf", "ZCaretaker Inspection Report — ${property.nameEn}")
        if (lang == AppLanguage.EN) {
            "Inspection PDF generated (${file.name})"
        } else {
            "निरीक्षण PDF तैयार है (${file.name})"
        }
    }

    fun generateAndShareCaStatementPdf(
        context: Context,
        property: Property,
        entries: List<LedgerEntry>,
        lang: AppLanguage
    ): Result<String> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#1B4D3E")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerPaint = Paint().apply {
            color = Color.parseColor("#19211E")
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#222222")
            textSize = 11f
        }

        var y = 48f
        canvas.drawText("ZCaretaker — CA Monthly Financial Statement (INR)", 40f, y, titlePaint)
        y += 22f
        canvas.drawText("Property: ${property.nameEn} (${property.locationEn})", 40f, y, bodyPaint)
        y += 16f
        canvas.drawText("Owner: ${property.ownerName}   |   Period: Dec 2026", 40f, y, bodyPaint)
        y += 24f

        val income = entries.filter { it.type == LedgerType.RENT_INCOME }.sumOf { it.amountInr }
        val propExpenses = entries.filter {
            it.type != LedgerType.RENT_INCOME && it.type != LedgerType.CARETAKER_SERVICE_FEE
        }.sumOf { it.amountInr }
        val serviceFees = entries.filter { it.type == LedgerType.CARETAKER_SERVICE_FEE }.sumOf { it.amountInr }
        val net = income - propExpenses

        canvas.drawText("Rent Income: Rs $income  |  Property Expenses: Rs $propExpenses  |  Net Property Cashflow: Rs $net", 40f, y, headerPaint)
        y += 18f
        canvas.drawText("Caretaker Service Fees (Kept Separate): Rs $serviceFees", 40f, y, bodyPaint)
        y += 24f
        canvas.drawText("Itemized Records (Audit-Locked)", 40f, y, headerPaint)
        y += 18f

        for (e in entries) {
            val sign = if (e.type == LedgerType.RENT_INCOME) "+" else "-"
            val category = if (e.type == LedgerType.CARETAKER_SERVICE_FEE) "[Service Fee]" else "[${e.type.name}]"
            val receipt = e.receiptCode?.let { " | Receipt: $it" } ?: ""
            canvas.drawText("${e.dateLabel} | $sign Rs ${e.amountInr} | ${e.titleEn} $category$receipt", 40f, y, bodyPaint)
            y += 16f
        }

        doc.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "ZCaretaker_CA_Statement_${property.id}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        shareFile(context, file, "application/pdf", "ZCaretaker CA Statement (INR) — ${property.nameEn}")
        if (lang == AppLanguage.EN) {
            "CA Statement PDF exported (${file.name})"
        } else {
            "CA स्टेटमेंट PDF एक्सपोर्ट हुआ (${file.name})"
        }
    }

    fun generateAndShareCaCsv(
        context: Context,
        property: Property,
        entries: List<LedgerEntry>,
        lang: AppLanguage
    ): Result<String> = runCatching {
        val sb = StringBuilder()
        sb.appendLine("Date,Property,Category,Description,Amount_INR,Direction,Payment_Or_Receipt_Ref,Caretaker_Fee_Separate")
        for (e in entries) {
            val direction = if (e.type == LedgerType.RENT_INCOME) "CREDIT" else "DEBIT"
            val isSeparateFee = if (e.type == LedgerType.CARETAKER_SERVICE_FEE) "YES" else "NO"
            val ref = e.paymentReference ?: e.receiptCode ?: ""
            val cleanTitle = e.titleEn.replace(",", " ")
            sb.appendLine("${e.dateLabel},${property.nameEn},${e.type.name},$cleanTitle,${e.amountInr},$direction,$ref,$isSeparateFee")
        }

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "ZCaretaker_CA_Statement_${property.id}.csv")
        file.writeText(sb.toString())

        shareFile(context, file, "text/csv", "ZCaretaker CA CSV — ${property.nameEn}")
        if (lang == AppLanguage.EN) {
            "CA CSV exported (${file.name})"
        } else {
            "CA CSV एक्सपोर्ट हुआ (${file.name})"
        }
    }

    private fun drawWrapped(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = ""
        for (word in words) {
            if ((line + word).length > 82) {
                canvas.drawText(line.trim(), x, y, paint)
                y += 14f
                line = "$word "
            } else {
                line += "$word "
            }
        }
        if (line.isNotBlank()) {
            canvas.drawText(line.trim(), x, y, paint)
            y += 16f
        }
        return y
    }

    private fun shareFile(context: Context, file: File, mimeType: String, subject: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
