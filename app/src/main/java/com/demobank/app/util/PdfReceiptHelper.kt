package com.demobank.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Writes demo PDFs into the public Downloads folder (MediaStore)
 * so BrowserStack / device file-download tests can observe them.
 */
object PdfReceiptHelper {

    data class SavedPdf(val uri: Uri, val displayName: String)

    fun createDepositReceipt(context: Context, userName: String, amount: Double): Uri {
        val date = now()
        return writePdf(context, "deposit_receipt_${stamp()}.pdf") { canvas, title, body ->
            var y = 40f
            canvas.drawText("DemoBank", 40f, y, title); y += 28f
            canvas.drawText("Deposit Receipt", 40f, y, title); y += 36f
            canvas.drawText("Date: $date", 40f, y, body); y += 22f
            canvas.drawText("Account Holder: $userName", 40f, y, body); y += 22f
            canvas.drawText("Amount: $${"%.2f".format(amount)}", 40f, y, body)
        }.uri
    }

    fun createShopReceipt(
        context: Context,
        product: String,
        sku: String,
        amount: Double,
        region: String
    ): SavedPdf {
        val date = now()
        return writePdf(context, "nexus_shop_receipt_${stamp()}.pdf") { canvas, title, body ->
            var y = 40f
            canvas.drawText("Nexus Shop", 40f, y, title); y += 28f
            canvas.drawText("Order Receipt", 40f, y, title); y += 36f
            canvas.drawText("Date: $date", 40f, y, body); y += 22f
            canvas.drawText("Item: $product", 40f, y, body); y += 22f
            canvas.drawText("SKU: $sku", 40f, y, body); y += 22f
            canvas.drawText("Ship to: $region", 40f, y, body); y += 22f
            canvas.drawText("Total: $${"%.2f".format(amount)}", 40f, y, body); y += 28f
            canvas.drawText("Saved to device Downloads.", 40f, y, body)
        }
    }

    fun createTravelReceipt(
        context: Context,
        traveler: String,
        booking: String,
        amount: Double
    ): SavedPdf {
        val date = now()
        return writePdf(context, "horizon_booking_${stamp()}.pdf") { canvas, title, body ->
            var y = 40f
            canvas.drawText("Horizon Travel", 40f, y, title); y += 28f
            canvas.drawText("Booking Receipt", 40f, y, title); y += 36f
            canvas.drawText("Date: $date", 40f, y, body); y += 22f
            canvas.drawText("Traveler: $traveler", 40f, y, body); y += 22f
            canvas.drawText("Booking: $booking", 40f, y, body); y += 22f
            canvas.drawText("Amount: $${"%.2f".format(amount)}", 40f, y, body); y += 28f
            canvas.drawText("Confirmation NXS-482-412", 40f, y, body)
        }
    }

    fun createSampleLabReport(context: Context, patient: String): SavedPdf {
        val date = now()
        return writePdf(context, "sample_lab_report_${stamp()}.pdf") { canvas, title, body ->
            var y = 40f
            canvas.drawText("Nexus Health", 40f, y, title); y += 28f
            canvas.drawText("Sample Lab Report", 40f, y, title); y += 36f
            canvas.drawText("Patient: $patient", 40f, y, body); y += 22f
            canvas.drawText("Date: $date", 40f, y, body); y += 22f
            canvas.drawText("HbA1c: 5.4%", 40f, y, body); y += 22f
            canvas.drawText("LDL: 98 mg/dL", 40f, y, body); y += 22f
            canvas.drawText("TSH: 1.8 mIU/L", 40f, y, body); y += 28f
            canvas.drawText("For file-download testing only.", 40f, y, body)
        }
    }

    private fun writePdf(
        context: Context,
        displayName: String,
        draw: (android.graphics.Canvas, Paint, Paint) -> Unit
    ): SavedPdf {
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(300, 420, 1).create())
        val title = Paint().apply { textSize = 16f; isFakeBoldText = true }
        val body = Paint().apply { textSize = 11f }
        draw(page.canvas, title, body)
        document.finishPage(page)

        val bytes = java.io.ByteArrayOutputStream().use { out ->
            document.writeTo(out)
            document.close()
            out.toByteArray()
        }
        val uri = saveBytesToDownloads(context, displayName, bytes)
            ?: saveBytesToCache(context, displayName, bytes)
        return SavedPdf(uri, displayName)
    }

    private fun saveBytesToDownloads(context: Context, displayName: String, bytes: ByteArray): Uri? {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
            }
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Files.getContentUri("external")
            }
            val uri = context.contentResolver.insert(collection, values) ?: return@runCatching null
            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                context.contentResolver.update(uri, values, null, null)
            }
            uri
        }.getOrNull()
    }

    private fun saveBytesToCache(context: Context, displayName: String, bytes: ByteArray): Uri {
        val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val file = File(dir, displayName)
        file.writeBytes(bytes)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun now(): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

    private fun stamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
}
