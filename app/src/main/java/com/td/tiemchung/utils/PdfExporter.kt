package com.td.tiemchung.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.td.tiemchung.data.ChildProfile
import com.td.tiemchung.data.VaccineRecord
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportToPdf(context: Context, child: ChildProfile, records: List<VaccineRecord>) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply { color = Color.rgb(216, 27, 96); style = Paint.Style.FILL }
        val titlePaint = Paint().apply { color = Color.WHITE; textSize = 15f; isFakeBoldText = true }
        val sectionPaint = Paint().apply { color = Color.rgb(216, 27, 96); textSize = 12f; isFakeBoldText = true }
        val textPaint = Paint().apply { color = Color.BLACK; textSize = 10f }

        canvas.drawRect(0f, 0f, 595f, 65f, headerPaint)
        canvas.drawText("SỔ THEO DÕI TIÊM CHỦNG CÁ NHÂN - TD TIÊM CHỦNG SL", 25f, 30f, titlePaint)
        canvas.drawText("HỒ SƠ SỨC KHỎE NHI KHOA: ${child.fullName.uppercase()}", 25f, 50f, textPaint.apply { color = Color.WHITE })

        textPaint.color = Color.BLACK
        var y = 90f
        canvas.drawText("1. THÔNG TIN HÀNH CHÍNH CỦA BÉ", 25f, y, sectionPaint)
        y += 18f
        canvas.drawText("Họ và tên: ${child.fullName}   |   Ngày sinh: ${child.dob} (${child.gender})", 25f, y, textPaint)
        y += 15f
        canvas.drawText("Mã TCQG: ${child.nationalImmunizationId}   |   SĐT: ${child.phoneNumber}", 25f, y, textPaint)
        y += 15f
        canvas.drawText("Địa chỉ: ${child.address}", 25f, y, textPaint)

        y += 28f
        canvas.drawText("2. CHI TIẾT CÁC MŨI VẮC-XIN ĐÃ TIÊM & LỊCH NHẮC", 25f, y, sectionPaint)
        y += 18f

        records.take(35).forEach { r ->
            val status = if (r.isCompleted) "[Đã tiêm]" else "[Hẹn nhắc]"
            canvas.drawText("$status ${r.dateAdministered} - ${r.vaccineName} (${r.doseNumber}) - ${r.facility}", 25f, y, textPaint)
            y += 15f
        }

        doc.finishPage(page)
        val fileName = "So_Tiem_Chung_${child.fullName.replace(" ", "_")}.pdf"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { out -> doc.writeTo(out) }
                }
            } else {
                val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
                FileOutputStream(file).use { out -> doc.writeTo(out) }
            }
            Toast.makeText(context, "Đã lưu PDF vào thư mục Downloads: $fileName", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Lỗi xuất PDF: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            doc.close()
        }
    }
}
