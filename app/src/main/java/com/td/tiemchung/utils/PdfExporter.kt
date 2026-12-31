package com.td.tiemchung.utils

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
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
        val pageW = 842
        val pageH = 595
        val pink = Color.rgb(216, 27, 96)
        val blue = Color.rgb(21, 101, 192)
        val fill = Paint().apply { style = Paint.Style.FILL }
        val border = Paint().apply { color = Color.rgb(190, 190, 190); style = Paint.Style.STROKE; strokeWidth = 0.8f }
        val infoBorder = Paint().apply { color = Color.rgb(240, 175, 198); style = Paint.Style.STROKE; strokeWidth = 0.8f }
        val titleP = Paint().apply { color = Color.WHITE; textSize = 14f; isFakeBoldText = true; isAntiAlias = true }
        val secP = Paint().apply { color = pink; textSize = 11f; isFakeBoldText = true; isAntiAlias = true }
        val thP = Paint().apply { color = Color.WHITE; textSize = 9f; isFakeBoldText = true; isAntiAlias = true }
        val tdP = Paint().apply { color = Color.BLACK; textSize = 8.5f; isAntiAlias = true }
        val tdB = Paint().apply { color = Color.BLACK; textSize = 8.5f; isFakeBoldText = true; isAntiAlias = true }
        val lblP = Paint().apply { color = Color.rgb(136, 14, 79); textSize = 8.5f; isFakeBoldText = true; isAntiAlias = true }

        val tpNormal = TextPaint().apply { color = Color.BLACK; textSize = 8.2f; isAntiAlias = true }
        val tpBold = TextPaint().apply { color = Color.BLACK; textSize = 8.2f; isFakeBoldText = true; isAntiAlias = true }

        fun makeLayout(text: String, paint: TextPaint, widthPx: Int, align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL): StaticLayout {
            val safeW = widthPx.coerceAtLeast(10)
            return StaticLayout.Builder.obtain(text, 0, text.length, paint, safeW)
                .setAlignment(align)
                .setLineSpacing(1.5f, 1.0f)
                .setIncludePad(false)
                .build()
        }

        val cols = floatArrayOf(25f, 52f, 205f, 300f, 372f, 434f, 582f, 650f, 817f)
        val headers = arrayOf("STT", "Bệnh phòng ngừa", "Tên vắc-xin", "Mũi số", "Ngày tiêm", "Cơ sở tiêm chủng", "Chi phí", "Ghi chú chi tiết")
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
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
        var c = page.canvas

        fun drawHeader(yTop: Float, bg: Int) {
            fill.color = bg
            c.drawRect(cols[0], yTop, cols[8], yTop + 22f, fill)
            for (i in 0..7) {
                c.drawRect(cols[i], yTop, cols[i + 1], yTop + 22f, border)
                c.drawText(headers[i], cols[i] + 4f, yTop + 15f, thP)
            }
        }

        // Banner tiêu đề trang ngang
        fill.color = pink
        c.drawRect(25f, 18f, 817f, 62f, fill)
        c.drawText("SỔ THEO DÕI TIÊM CHỦNG & PHÁT TRIỂN - TD TIÊM CHỦNG SL", 38f, 38f, titleP)
        c.drawText("HỒ SƠ SỨC KHỎE NHI KHOA CHUẨN Y TẾ (BẢN ĐẦY ĐỦ CHI TIẾT)", 38f, 54f, thP)

        // I. THÔNG TIN HÀNH CHÍNH CHIA ĐỀU 3 CỘT CÂN ĐỐI (25 -> 289 -> 553 -> 817, mỗi cột 264pt)
        var y = 76f
        c.drawText("I. THÔNG TIN HÀNH CHÍNH CỦA BÉ", 25f, y, secP); y += 6f
        val iCols = floatArrayOf(25f, 289f, 553f, 817f)
        val row1H = 22f
        val row2H = 22f
        val row3H = 22f

        // Hàng 1: Họ tên | Ngày sinh & Giới tính | Cân nặng & Chiều cao
        fill.color = Color.rgb(252, 228, 236)
        c.drawRect(iCols[0], y, iCols[3], y + row1H, fill)
        for (i in 0..2) c.drawRect(iCols[i], y, iCols[i + 1], y + row1H, infoBorder)
        c.drawText("Họ và tên bé: ", iCols[0] + 8f, y + 14.5f, lblP)
        c.drawText(child.fullName.uppercase(), iCols[0] + 68f, y + 14.5f, tdB)
        c.drawText("Ngày sinh / Giới tính: ", iCols[1] + 8f, y + 14.5f, lblP)
        c.drawText("${child.dob}  (${child.gender})", iCols[1] + 102f, y + 14.5f, tdP)
        c.drawText("Chỉ số hiện tại: ", iCols[2] + 8f, y + 14.5f, lblP)
        c.drawText("$displayWeight  |  $displayHeight", iCols[2] + 75f, y + 14.5f, tdB)
        y += row1H

        // Hàng 2: Mã số sổ / BN | Mã tiêm chủng quốc gia | Số điện thoại
        fill.color = Color.WHITE
        c.drawRect(iCols[0], y, iCols[3], y + row2H, fill)
        for (i in 0..2) c.drawRect(iCols[i], y, iCols[i + 1], y + row2H, infoBorder)
        c.drawText("Mã sổ / BN: ", iCols[0] + 8f, y + 14.5f, lblP)
        c.drawText(child.recordCode, iCols[0] + 62f, y + 14.5f, tdP)
        c.drawText("Mã tiêm chủng QG: ", iCols[1] + 8f, y + 14.5f, lblP)
        c.drawText(child.nationalImmunizationId, iCols[1] + 92f, y + 14.5f, tdP)
        c.drawText("Số điện thoại: ", iCols[2] + 8f, y + 14.5f, lblP)
        c.drawText(child.phoneNumber, iCols[2] + 72f, y + 14.5f, tdP)
        y += row2H

        // Hàng 3: Địa chỉ liên hệ trải rộng toàn chiều ngang 792pt
        fill.color = Color.rgb(254, 245, 248)
        c.drawRect(iCols[0], y, iCols[3], y + row3H, fill)
        c.drawRect(iCols[0], y, iCols[3], y + row3H, infoBorder)
        c.drawText("Địa chỉ liên hệ: ", iCols[0] + 8f, y + 14.5f, lblP)
        c.drawText(child.address, iCols[0] + 78f, y + 14.5f, tdP)
        y += row3H + 14f

        val groups = listOf(
            Triple("II. CÁC MŨI VẮC-XIN ĐÃ TIÊM", records.filter { it.isCompleted }, pink),
            Triple("III. LỊCH HẸN TIÊM NHẮC LẠI", records.filter { !it.isCompleted }, Color.rgb(230, 81, 0))
        )

        groups.forEach { (title, list, color) ->
            if (list.isNotEmpty()) {
                if (y > 490f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()); c = page.canvas; y = 30f }
                secP.color = color
                c.drawText("$title (${list.size} MŨI)", 25f, y, secP); y += 6f
                drawHeader(y, color); y += 22f

                list.forEachIndexed { idx, r ->
                    val vals = arrayOf(
                        "${idx + 1}",
                        r.diseaseName,
                        r.vaccineName,
                        r.doseNumber,
                        r.dateAdministered,
                        r.facility,
                        fmtCost(r.cost),
                        r.note.ifBlank { "-" }
                    )
                    val layouts = Array(8) { i ->
                        val colW = (cols[i + 1] - cols[i] - 8f).toInt()
                        val p = if (i == 2 || i == 6) tpBold else tpNormal
                        val al = if (i == 0) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
                        makeLayout(vals[i], p, colW, al)
                    }
                    val rowH = (layouts.maxOf { it.height } + 10f).coerceAtLeast(20f)

                    if (y + rowH > 565f) {
                        doc.finishPage(page); pageNum++
                        page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                        c = page.canvas; y = 30f
                        drawHeader(y, color); y += 22f
                    }

                    fill.color = if (idx % 2 == 1) Color.rgb(248, 249, 250) else Color.WHITE
                    c.drawRect(cols[0], y, cols[8], y + rowH, fill)

                    for (i in 0..7) {
                        c.drawRect(cols[i], y, cols[i + 1], y + rowH, border)
                        c.save()
                        val dy = y + (rowH - layouts[i].height) / 2f
                        c.translate(cols[i] + 4f, dy)
                        layouts[i].draw(c)
                        c.restore()
                    }
                    y += rowH
                }

                val subTotal = list.sumOf { it.cost }
                if (y + 24f > 565f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()); c = page.canvas; y = 30f }
                fill.color = Color.rgb(255, 248, 225)
                c.drawRect(cols[0], y, cols[8], y + 22f, fill)
                c.drawRect(cols[0], y, cols[6], y + 22f, border)
                c.drawRect(cols[6], y, cols[7], y + 22f, border)
                c.drawRect(cols[7], y, cols[8], y + 22f, border)
                c.drawText("TỔNG CHI PHÍ MỤC NÀY:", cols[5] + 4f, y + 15f, tdB)
                c.drawText(if (subTotal > 0L) "${moneyFmt.format(subTotal)}đ" else "0đ", cols[6] + 4f, y + 15f, tdB)
                y += 36f
            }
        }

        // IV. BẢNG THEO DÕI CHỈ SỐ CÂN NẶNG - CHIỀU CAO
        if (growthRecords.isNotEmpty()) {
            if (y > 490f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()); c = page.canvas; y = 30f }
            secP.color = blue
            c.drawText("IV. THEO DÕI CHỈ SỐ CÂN NẶNG - CHIỀU CAO (${growthRecords.size} MỐC ĐO)", 25f, y, secP); y += 6f
            val gCols = floatArrayOf(25f, 75f, 320f, 480f, 645f, 817f)
            val gHeaders = arrayOf("STT", "Mốc tháng tuổi", "Ngày đo", "Cân nặng", "Chiều cao")
            fill.color = blue
            c.drawRect(gCols[0], y, gCols[5], y + 22f, fill)
            for (i in 0..4) { c.drawRect(gCols[i], y, gCols[i + 1], y + 22f, border); c.drawText(gHeaders[i], gCols[i] + 6f, y + 15f, thP) }
            y += 22f
            growthRecords.forEachIndexed { idx, g ->
                val gVals = arrayOf("${idx + 1}", g.monthLabel, g.date, g.weight, g.height)
                val gLayouts = Array(5) { i ->
                    val colW = (gCols[i + 1] - gCols[i] - 10f).toInt()
                    makeLayout(gVals[i], if (i == 1) tpBold else tpNormal, colW)
                }
                val rowH = (gLayouts.maxOf { it.height } + 10f).coerceAtLeast(20f)
                if (y + rowH > 565f) { doc.finishPage(page); pageNum++; page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create()); c = page.canvas; y = 30f }
                fill.color = if (idx % 2 == 1) Color.rgb(240, 247, 255) else Color.WHITE
                c.drawRect(gCols[0], y, gCols[5], y + rowH, fill)
                for (i in 0..4) {
                    c.drawRect(gCols[i], y, gCols[i + 1], y + rowH, border)
                    c.save()
                    c.translate(gCols[i] + 5f, y + (rowH - gLayouts[i].height) / 2f)
                    gLayouts[i].draw(c)
                    c.restore()
                }
                y += rowH
            }
        }

        doc.finishPage(page)
        PdfTableHelper.saveAndOpen(context, doc, "So_Tiem_Chung_${child.fullName.replace(" ", "_")}.pdf")
    }
}

