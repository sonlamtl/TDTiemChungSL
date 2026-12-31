package com.td.tiemchung

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*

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
                if (records.isNotEmpty()) {
                    Surface(
                        onClick = { showChart = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1565C0)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.ShowChart, null, Modifier.size(12.dp), tint = Color.White)
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "Biểu đồ",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                }
                Surface(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFF1565C0))
                ) {
                    Text(
                        text = "+ Cập nhật",
                        fontSize = 10.5.sp,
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

    if (showChart) {
        GrowthChartDialog(records = records, onDismiss = { showChart = false })
    }

    editingRecord?.let { record ->
        AddGrowthDialog(
            childId = record.childId,
            nextId = record.id,
            initialRecord = record,
            onDismiss = { editingRecord = null },
            onSave = { updated ->
                onUpdateItem(updated)
                editingRecord = null
            }
        )
    }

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
fun GrowthChartDialog(records: List<GrowthRecord>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShowChart, null, tint = Color(0xFF1565C0), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Biểu đồ phát triển", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).background(Color(0xFF1565C0), CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text("Cân nặng (kg)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).background(Color(0xFFE65100), CircleShape))
                        Spacer(Modifier.width(4.dp))
                        Text("Chiều cao (cm)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    }
