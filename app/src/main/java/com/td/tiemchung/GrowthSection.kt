package com.td.tiemchung

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*

@Composable
fun GrowthTrackerCard(
    records: List<GrowthRecord>,
    onAddClick: () -> Unit,
    onDeleteItem: (GrowthRecord) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        border = BorderStroke(1.dp, Color(0xFF90CAF9)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MonitorWeight, null, Modifier.size(18.dp), tint = Color(0xFF1565C0))
                Spacer(Modifier.width(6.dp))
                Text("Chỉ số Cân nặng - Chiều cao theo tháng", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0D47A1), modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF1565C0)),
                    label = { Text("+ Cập nhật", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0)) }
                )
            }
            if (records.isEmpty()) {
                Text("Chưa có dữ liệu đo. Bấm '+ Cập nhật' để thêm mốc tháng mới.", fontSize = 11.5.sp, color = Color(0xFF555555))
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(records) { g ->
                        Surface(color = Color.White, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(0xFFBBDEFB))) {
                            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("${g.monthLabel} (${g.date})", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF1565C0))
                                    Text("Nặng: ${g.weight} • Cao: ${g.height}", fontSize = 11.5.sp, color = Color(0xFF333333))
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.Close, "Xóa", Modifier.size(14.dp).clickable { onDeleteItem(g) }, tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddGrowthDialog(childId: Int, nextId: Int, onDismiss: () -> Unit, onSave: (GrowthRecord) -> Unit) {
    var month by remember { mutableStateOf("34 tháng") }
    var date by remember { mutableStateOf("30/12/2026") }
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cập nhật chỉ số theo tháng") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Mốc tháng (VD: 18 tháng)") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Ngày đo (dd/MM/yyyy)") })
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Cân nặng (VD: 13,2 kg)") })
                OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Chiều cao (VD: 92 cm)") })
            }
        },
        confirmButton = {
            Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)), onClick = {
                if (weight.isNotBlank() || height.isNotBlank()) {
                    onSave(GrowthRecord(nextId, childId, month, date, weight.ifBlank { "-" }, height.ifBlank { "-" }))
                }
            }) { Text("Lưu chỉ số") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}
