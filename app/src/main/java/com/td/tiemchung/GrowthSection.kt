package com.td.tiemchung

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrowthTrackerCard(
    records: List<GrowthRecord>,
    onAddClick: () -> Unit,
    onDeleteItem: (GrowthRecord) -> Unit,
    onUpdateItem: (GrowthRecord) -> Unit
) {
    var editingRecord by remember { mutableStateOf<GrowthRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<GrowthRecord?>(null) }
    var showChart by remember { mutableStateOf(false) }

    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)), border = BorderStroke(1.dp, Color(0xFF90CAF9)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.MonitorWeight, null, Modifier.size(16.dp), tint = Color(0xFF1565C0))
                Spacer(Modifier.width(5.dp))
                Text("Cân nặng & Chiều cao", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0D47A1), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (records.isNotEmpty()) {
                    Surface(onClick = { showChart = true }, shape = RoundedCornerShape(14.dp), color = Color(0xFF1565C0)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) {
                            Icon(Icons.Default.ShowChart, null, Modifier.size(12.dp), tint = Color.White)
                            Spacer(Modifier.width(3.dp))
                            Text("Biểu đồ", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                }
                Surface(onClick = onAddClick, shape = RoundedCornerShape(14.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFF1565C0))) {
                    Text("+ Cập nhật", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0), maxLines = 1, softWrap = false, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            if (records.isEmpty()) {
                Text("Chưa có dữ liệu. Bấm '+ Cập nhật' để thêm.", fontSize = 11.sp, color = Color(0xFF555555), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(records) { g ->
                        Surface(onClick = { editingRecord = g }, color = Color.White, shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Color(0xFFBBDEFB))) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("${g.monthLabel} (${g.date})", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF1565C0), maxLines = 1, softWrap = false)
                                    Text("Nặng: ${g.weight} • Cao: ${g.height}", fontSize = 11.sp, color = Color(0xFF333333), maxLines = 1, softWrap = false)
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Close, "Xóa", Modifier.size(16.dp).clickable { deletingRecord = g }.padding(2.dp), tint = Color(0xFFD32F2F))
                            }
                        }
                    }
                }
            }
        }
    }
        if (showChart) {
        AlertDialog(
            onDismissRequest = { showChart = false },
            title = { Text("Biểu đồ phát triển", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(true, false).forEach { isWeight ->
                        val title = if (isWeight) "Cân nặng (kg)" else "Chiều cao (cm)"
                        val lineColor = if (isWeight) Color(0xFF1565C0) else Color(0xFFE65100)
                        val bgColor = if (isWeight) Color(0xFFF3F8FF) else Color(0xFFFFF8F1)
                        val rawTexts = records.map { if (isWeight) it.weight else it.height }
                        val values = rawTexts.map { it.replace(",", ".").replace(Regex("[^0-9.]"), "").toFloatOrNull() }
                        val validVals = values.filterNotNull()
                        Surface(color = bgColor, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, lineColor.copy(alpha = 0.25f)), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = lineColor)
                                if (validVals.isEmpty()) {
                                    Text("Chưa có số liệu hợp lệ", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))
                                } else {
                                    val minV = (validVals.minOrNull() ?: 0f) * 0.9f
                                    val maxV = ((validVals.maxOrNull() ?: 10f) * 1.1f).coerceAtLeast(minV + 1f)
                                    Canvas(modifier = Modifier.fillMaxWidth().height(85.dp).padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        val w = size.width; val h = size.height
                                        for (i in 0..2) drawLine(Color.LightGray.copy(alpha = 0.5f), Offset(0f, h * i / 2f), Offset(w, h * i / 2f), 1f)
                                        val path = Path(); var started = false; val count = values.size
                                        values.forEachIndexed { idx, v ->
                                            if (v != null) {
                                                val x = if (count == 1) w / 2f else w * idx / (count - 1).toFloat()
                                                val y = h - (((v - minV) / (maxV - minV)) * h)
                                                if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
                                            }
                                        }
                                        drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                                        values.forEachIndexed { idx, v ->
                                            if (v != null) {
                                                val x = if (count == 1) w / 2f else w * idx / (count - 1).toFloat()
                                                val y = h - (((v - minV) / (maxV - minV)) * h)
                                                drawCircle(Color.White, 5.dp.toPx(), Offset(x, y))
                                                drawCircle(lineColor, 3.5.dp.toPx(), Offset(x, y))
                                            }
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        records.forEachIndexed { idx, rec ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                                Text(rawTexts.getOrElse(idx) { "-" }, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = lineColor, maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                                                Text(rec.monthLabel, fontSize = 9.sp, color = Color.DarkGray, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)), onClick = { showChart = false }) { Text("Đóng", maxLines = 1, softWrap = false) } }
        )
    }

    editingRecord?.let { record ->
        AddGrowthDialog(record.childId, record.id, record, { editingRecord = null }) { updated -> onUpdateItem(updated); editingRecord = null }
    }

    deletingRecord?.let { record ->
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            title = { Text("Xác nhận xóa", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc muốn xóa chỉ số mốc ${record.monthLabel} (${record.date}) không?", fontSize = 13.sp) },
            confirmButton = { Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)), onClick = { onDeleteItem(record); deletingRecord = null }) { Text("Xóa", maxLines = 1, softWrap = false) } },
            dismissButton = { TextButton(onClick = { deletingRecord = null }) { Text("Hủy", maxLines = 1, softWrap = false) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGrowthDialog(childId: Int, nextId: Int, initialRecord: GrowthRecord? = null, onDismiss: () -> Unit, onSave: (GrowthRecord) -> Unit) {
    var month by remember { mutableStateOf(initialRecord?.monthLabel ?: "34 tháng") }
    var date by remember { mutableStateOf(initialRecord?.date ?: "31/12/2026") }
    var weight by remember { mutableStateOf(if (initialRecord?.weight == "-") "" else initialRecord?.weight ?: "") }
    var height by remember { mutableStateOf(if (initialRecord?.height == "-") "" else initialRecord?.height ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialRecord != null) "Sửa chỉ số theo tháng" else "Cập nhật chỉ số theo tháng", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Mốc tháng (VD: 18 tháng)") }, singleLine = true)
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Ngày đo (dd/MM/yyyy)") }, singleLine = true)
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Cân nặng (VD: 13,2 kg)") }, singleLine = true)
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Chiều cao (VD: 92 cm)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)), onClick = {
                if (weight.isNotBlank() || height.isNotBlank()) onSave(GrowthRecord(nextId, childId, month, date, weight.ifBlank { "-" }, height.ifBlank { "-" }))
            }) { Text(if (initialRecord != null) "Cập nhật" else "Lưu chỉ số", maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", maxLines = 1, softWrap = false) } }
    )
}
