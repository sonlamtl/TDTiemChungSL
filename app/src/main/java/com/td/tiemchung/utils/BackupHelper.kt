package com.td.tiemchung.utils

import android.content.Context
import android.net.Uri
import android.widget.Toast
import com.google.gson.Gson
import com.td.tiemchung.data.*

data class BackupPayload(
    val children: List<ChildProfile>,
    val records: List<VaccineRecord>,
    val growthRecords: List<GrowthRecord>? = null
)

object BackupHelper {
    private val gson = Gson()

    fun exportJson(context: Context, uri: Uri) {
        try {
            val payload = BackupPayload(
                children = AppStorage.loadChildren(context),
                records = AppStorage.loadRecords(context),
                growthRecords = GrowthStorage.load(context)
            )
            context.contentResolver.openOutputStream(uri)?.use {
                it.write(gson.toJson(payload).toByteArray())
            }
            Toast.makeText(context, "Đã sao lưu toàn bộ dữ liệu (kèm chỉ số phát triển)!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Lỗi sao lưu: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun importJson(
        context: Context,
        uri: Uri,
        onDone: (MutableList<ChildProfile>, MutableList<VaccineRecord>, MutableList<GrowthRecord>) -> Unit
    ) {
        try {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: return
            val payload = gson.fromJson(json, BackupPayload::class.java)
            if (payload.children.isNotEmpty()) {
                AppStorage.saveChildren(context, payload.children)
                AppStorage.saveRecords(context, payload.records)
                val growthList = payload.growthRecords?.toMutableList() ?: GrowthStorage.load(context)
                if (payload.growthRecords != null) {
                    GrowthStorage.save(context, growthList)
                }
                onDone(payload.children.toMutableList(), payload.records.toMutableList(), growthList)
                Toast.makeText(
                    context,
                    "Khôi phục thành công ${payload.records.size} mũi tiêm & ${growthList.size} mốc đo!",
                    Toast.LENGTH_LONG
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Tệp sao lưu không hợp lệ!", Toast.LENGTH_LONG).show()
        }
    }
}
