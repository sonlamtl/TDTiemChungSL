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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*

@Composable
fun GrowthTrackerCard(
    records: List<GrowthRecord>,
    onAddClick: () -> Unit,
    onDeleteItem: (GrowthRecord) -> Unit,
    onUpdateItem: ((GrowthRecord) -> Unit)? = null
) {
    var editingRecord by remember { mutableStateOf<GrowthRecord?>(null) }
    var deletingRecord by remember { mutableStateOf<GrowthRecord?>(null) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        border = BorderStroke(1.dp, Color(0xFF90CAF9)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.MonitorWeight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF1565C0)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "Cân nặng & Chiều cao",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF0D47A1),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Surface(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFF1565C0))
                ) {
                    Text(
                        text = "+ Cập nhật",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (records.isEmpty()) {
                Text(
                    text = "Chưa có dữ liệu. Bấm '+ Cập nhật' để thêm.",
                    fontSize = 11.sp,
                    color = Color(0xFF555555),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(records) { g ->
                        Surface(
                            onClick = { editingRecord = g },
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFBBDEFB))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${g.monthLabel} (${g.date})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color(0xFF1565C0),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "Nặng: ${g.weight} • Cao: ${g.height}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF333333),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Xóa",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { deletingRecord = g }
                                        .padding(2.dp),
                                    tint = Color(0xFFD32F2F)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Hộp thoại sửa nhanh khi chạm vào thẻ dữ liệu
    editingRecord?.let { record ->
        AddGrowthDialog(
            childId = record.childId,
            nextId = record.id,
            initialRecord = record,
            onDismiss = { editingRecord = null },
            onSave = { updated ->
                if (onUpdateItem != null) {
                    onUpdateItem(updated)
                } else {
                    onDeleteItem(record)
                    onUpdateItem?.invoke(updated)
                }
                editingRecord = null
            }
        )
    }

    // Hộp thoại xác nhận trước khi xóa
    deletingRecord?.let { record ->
        AlertDialog(
            onDismissRequest = { deletingRecord = null },
            title = { Text("Xác nhận xóa", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Bạn có chắc muốn xóa chỉ số mốc ${record.monthLabel} (${record.date}) không?",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    onClick = {
                        onDeleteItem(record)
                        deletingRecord = null
                    }
                ) { Text("Xóa", maxLines = 1, softWrap = false) }
            },
            dismissButton = {
                TextButton(onClick = { deletingRecord = null }) {
                    Text("Hủy", maxLines = 1, softWrap = false)
                }
            }
        )
    }
}

@Composable
fun AddGrowthDialog(
    childId: Int,
    nextId: Int,
    initialRecord: GrowthRecord? = null,
    onDismiss: () -> Unit,
    onSave: (GrowthRecord) -> Unit
) {
    var month by remember { mutableStateOf(initialRecord?.monthLabel ?: "34 tháng") }
    var date by remember { mutableStateOf(initialRecord?.date ?: "31/12/2026") }
    var weight by remember { mutableStateOf(if (initialRecord?.weight == "-") "" else initialRecord?.weight ?: "") }
    var height by remember { mutableStateOf(if (initialRecord?.height == "-") "" else initialRecord?.height ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialRecord != null) "Sửa chỉ số theo tháng" else "Cập nhật chỉ số theo tháng",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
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
                if (weight.isNotBlank() || height.isNotBlank()) {
                    onSave(GrowthRecord(nextId, childId, month, date, weight.ifBlank { "-" }, height.ifBlank { "-" }))
                }
            }) { Text(if (initialRecord != null) "Cập nhật" else "Lưu chỉ số", maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", maxLines = 1, softWrap = false) } }
    )
}
