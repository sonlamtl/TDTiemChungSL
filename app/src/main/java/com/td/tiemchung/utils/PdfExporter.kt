package com.td.tiemchung.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.td.tiemchung.data.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale

object PdfExporter {
    fun exportAndPreviewPdf(
        context: Context,
        child: ChildProfile,
        records: List<VaccineRecord>,
        growthRecords: List<GrowthRecord> = emptyList()
    ) {
        val doc = PdfDocument()
        val pink = Color.rgb(216, 27, 96)
        val blue = Color.rgb(21, 101, 192)
        val fill = Paint().apply { style = Paint.Style.FILL }
        val border = Paint().apply { color = Color.rgb(190, 190, 190); style = Paint.Style.STROKE; strokeWidth = 0.8f }
        val titleP = Paint().apply { color = Color.WHITE; textSize = 14f; isFakeBoldText = true; isAntiAlias = true }
        val secP = Paint().apply { color = pink; textSize = 11f; isFakeBoldText = true; isAntiAlias = true }
        val thP = Paint().apply { color = Color.WHITE; textSize = 9f; isFakeBoldText = true; isAntiAlias = true }
        val tdP = Paint().apply { color = Color.BLACK; textSize = 8.5f; isAntiAlias = true }
        val tdB = Paint().apply { color = Color.BLACK; textSize = 8.5f; isFakeBoldText = true; isAntiAlias = true }

        val cols = floatArrayOf(25f, 50f, 150f, 235f, 295f, 360f, 495f, 570f)
        val headers = arrayOf("STT", "Bệnh phòng ngừa", "Tên vắc-xin", "Mũi số", "Ngày tiêm", "Cơ sở tiêm chủng", "Chi phí")
        fun cut(s: String, m: Int) = if (s.length > m) s.substring(0, m - 2) + ".." else s
        val moneyFmt = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        fun fmtCost(v: Long) = if (v > 0L) "${moneyFmt.format(v)}đ" else "-"

        val latestGrowth = growthRecords.maxWithOrNull(
            compareBy<GrowthRecord> {
                try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.date)?.time ?: 0L } catch (_: Exception) { 0L }
            }.thenBy { it.id }
        )
        val displayWeight = latestGrowth?.weight?.takeIf { it.isNotBlank() && it != "-" } ?: child.weight
        val displayHeight = latestGrowth?.height?.takeIf { it.isNotBlank() && it != "-" } ?: child.height

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
        var c = page.canvas

        fun drawHeader(yTop: Float, bg: Int) {
            fill.color = bg
            c.drawRect(cols[0], yTop, cols[7], yTop + 22f, fill)
            for (i in 0..6) {
                c.drawRect(cols[i], yTop, cols[i + 1], yTop + 22f, border)
                c.drawText(headers[i], cols[i] + 4f, yTop + 15f, thP)
            }
        }

        fill.color = pink
        c.drawRect(25f, 25f, 570f, 75f, fill)
        c.drawText("SỔ THEO DÕI TIÊM CHỦNG & PHÁT TRIỂN - TD TIÊM CHỦNG SL", 38f, 47f, titleP)
        c.drawText("HỒ SƠ SỨC KHỎE NHI KHOA CHUẨN Y TẾ", 38f, 64f, thP)

        var y = 90f
        c.drawText("I. THÔNG TIN HÀNH CHÍNH CỦA BÉ", 25f, y, secP); y += 8f
        fill.color = Color.rgb(252, 228, 236)
        c.drawRect(25f, y, 570f, y + 76f, fill); c.drawRect(25f, y, 570f, y + 76f, border)
        c.drawText("Họ và tên bé: ${child.fullName.uppercase()}", 35f, y + 16f, tdB)
        c.drawText("Ngày sinh: ${child.dob} (${child.gender})", 340f, y + 16f, tdP)
        c.drawText("Cân nặng hiện tại: $displayWeight   |   Chiều cao hiện tại: $displayHeight", 35f, y + 34f, tdB)
        c.drawText("Mã TCQG: ${child.nationalImmunizationId}   |   SĐT: ${child.phoneNumber}", 35f, y + 52f, tdP)
        c.drawText("Địa chỉ: ${child.address}", 35f, y + 70f, tdP)
        y += 94f

        val groups = listOf(
            Triple("II. CÁC MŨI VẮC-XIN ĐÃ TIÊM", records.filter { it.isCompleted }, pink),
            Triple("III. LỊCH HẸN TIÊM NHẮC LẠI", records.filter { !it.isCompleted }, Color.rgb(230, 81, 0))
        )

        groups.forEach { (title, list, color) ->
            if (list.isNotEmpty()) {
                if (y > 680f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create()); c = page.canvas; y = 35f }
                secP.color = color
                c.drawText("$title (${list.size} MŨI)", 25f, y, secP); y += 8f
                drawHeader(y, color); y += 22f
                list.forEachIndexed { idx, r ->
                    if (y > 780f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create()); c = page.canvas; y = 35f; drawHeader(y, color); y += 22f }
                    fill.color = if (idx % 2 == 1) Color.rgb(248, 249, 250) else Color.WHITE
                    c.drawRect(cols[0], y, cols[7], y + 20f, fill)
                    val vals = arrayOf("${idx + 1}", cut(r.diseaseName, 19), cut(r.vaccineName, 16), cut(r.doseNumber, 11), r.dateAdministered, cut(r.facility, 23), fmtCost(r.cost))
                    for (i in 0..6) {
                        c.drawRect(cols[i], y, cols[i + 1], y + 20f, border)
                        c.drawText(vals[i], cols[i] + 4f, y + 14f, if (i == 2 || i == 6) tdB else tdP)
                    }
                    y += 20f
                }
                // Dòng tổng cộng chi phí cuối mỗi bảng
                val subTotal = list.sumOf { it.cost }
                fill.color = Color.rgb(255, 248, 225)
                c.drawRect(cols[0], y, cols[7], y + 22f, fill)
                c.drawRect(cols[0], y, cols[6], y + 22f, border)
                c.drawRect(cols[6], y, cols[7], y + 22f, border)
                c.drawText("TỔNG CHI PHÍ MỤC NÀY:", cols[4] + 4f, y + 15f, tdB)
                c.drawText(if (subTotal > 0L) "${moneyFmt.format(subTotal)}đ" else "0đ", cols[6] + 4f, y + 15f, tdB)
                y += 38f
            }
        }

        // IV. BẢNG THEO DÕI CHỈ SỐ CÂN NẶNG - CHIỀU CAO
        if (growthRecords.isNotEmpty()) {
            if (y > 700f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create()); c = page.canvas; y = 35f }
            secP.color = blue
            c.drawText("IV. THEO DÕI CHỈ SỐ CÂN NẶNG - CHIỀU CAO (${growthRecords.size} MỐC ĐO)", 25f, y, secP); y += 8f
            val gCols = floatArrayOf(25f, 65f, 215f, 335f, 455f, 570f)
            val gHeaders = arrayOf("STT", "Mốc tháng tuổi", "Ngày đo", "Cân nặng", "Chiều cao")
            fill.color = blue
            c.drawRect(gCols[0], y, gCols[5], y + 22f, fill)
            for (i in 0..4) { c.drawRect(gCols[i], y, gCols[i + 1], y + 22f, border); c.drawText(gHeaders[i], gCols[i] + 6f, y + 15f, thP) }
            y += 22f
            growthRecords.forEachIndexed { idx, g ->
                if (y > 790f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create()); c = page.canvas; y = 35f }
                fill.color = if (idx % 2 == 1) Color.rgb(240, 247, 255) else Color.WHITE
                c.drawRect(gCols[0], y, gCols[5], y + 20f, fill)
                val vals = arrayOf("${idx + 1}", cut(g.monthLabel, 24), g.date, g.weight, g.height)
                for (i in 0..4) { c.drawRect(gCols[i], y, gCols[i + 1], y + 20f, border); c.drawText(vals[i], gCols[i] + 6f, y + 14f, if (i == 1) tdB else tdP) }
                y += 20f
            }
        }

        doc.finishPage(page)
        PdfTableHelper.saveAndOpen(context, doc, "So_Tiem_Chung_${child.fullName.replace(" ", "_")}.pdf")
    }
}
