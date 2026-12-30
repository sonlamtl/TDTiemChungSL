package com.td.tiemchung.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.td.tiemchung.data.ChildProfile
import com.td.tiemchung.data.VaccineRecord
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportAndPreviewPdf(context: Context, child: ChildProfile, records: List<VaccineRecord>) {
        val doc = PdfDocument()
        val headerPaint = Paint().apply { color = Color.rgb(216, 27, 96); style = Paint.Style.FILL }
        val titlePaint = Paint().apply { color = Color.WHITE; textSize = 15f; isFakeBoldText = true }
        val sectionPaint = Paint().apply { color = Color.rgb(216, 27, 96); textSize = 12f; isFakeBoldText = true }
        val textPaint = Paint().apply { color = Color.BLACK; textSize = 10f }

        var pageNumber = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
        var canvas = page.canvas

        canvas.drawRect(0f, 0f, 595f, 65f, headerPaint)
        canvas.drawText("SỔ THEO DÕI TIÊM CHỦNG CÁ NHÂN - TD TIÊM CHỦNG SL", 25f, 30f, titlePaint)
        canvas.drawText("HỒ SƠ SỨC KHỎE NHI KHOA: ${child.fullName.uppercase()}", 25f, 50f, textPaint.apply { color = Color.WHITE })

        textPaint.color = Color.BLACK
        var y = 90f
        canvas.drawText("1. THÔNG TIN HÀNH CHÍNH CỦA BÉ", 25f, y, sectionPaint); y += 18f
        canvas.drawText("Họ và tên: ${child.fullName}   |   Ngày sinh: ${child.dob} (${child.gender})", 25f, y, textPaint); y += 15f
        canvas.drawText("Mã TCQG: ${child.nationalImmunizationId}   |   SĐT: ${child.phoneNumber}", 25f, y, textPaint); y += 15f
        canvas.drawText("Địa chỉ: ${child.address}", 25f, y, textPaint); y += 28f

        canvas.drawText("2. CHI TIẾT TOÀN BỘ CÁC MŨI VẮC-XIN (${records.size} MŨI)", 25f, y, sectionPaint); y += 20f

        records.forEachIndexed { index, r ->
            if (y > 795f) {
                doc.finishPage(page)
                pageNumber++
                page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
                canvas = page.canvas
                y = 45f
                canvas.drawText("SỔ TIÊM CHỦNG: ${child.fullName.uppercase()} (Trang $pageNumber)", 25f, y, sectionPaint)
                y += 22f
            }
            val status = if (r.isCompleted) "[Đã tiêm]" else "[Hẹn nhắc]"
            canvas.drawText("${index + 1}. $status ${r.dateAdministered} - ${r.vaccineName} (${r.doseNumber}) - ${r.facility}", 25f, y, textPaint)
            y += 16f
        }
        doc.finishPage(page)

        val fileName = "So_Tiem_Chung_${child.fullName.replace(" ", "_")}.pdf"
        try {
            val cacheFile = File(context.cacheDir, fileName)
            FileOutputStream(cacheFile).use { doc.writeTo(it) }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                    context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
                }
            } else {
                val dlFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
                FileOutputStream(dlFile).use { doc.writeTo(it) }
            }

            val previewUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", cacheFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(previewUri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            context.startActivity(Intent.createChooser(intent, "Xem trước Sổ Tiêm Chủng PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Đã lưu vào Downloads ($fileName)", Toast.LENGTH_LONG).show()
        } finally {
            doc.close()
        }
    }
}
