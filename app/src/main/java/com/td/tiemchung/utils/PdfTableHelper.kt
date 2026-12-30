package com.td.tiemchung.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfTableHelper {
    fun saveAndOpen(context: Context, doc: PdfDocument, fileName: String) {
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
            Toast.makeText(context, "Đã lưu vào Downloads: $fileName", Toast.LENGTH_LONG).show()
        } finally {
            doc.close()
        }
    }
}
