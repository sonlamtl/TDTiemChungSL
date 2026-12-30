package com.td.tiemchung

import androidx.compose.foundation.clickable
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
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun MainVaccinationBody(
    pad: PaddingValues, children: List<ChildProfile>, selectedChild: ChildProfile?,
    records: List<VaccineRecord>, onSelectChild: (Int) -> Unit, onAddChild: () -> Unit,
    onDeleteChild: (ChildProfile) -> Unit, onPickAvatar: () -> Unit,
    onEditChild: () -> Unit, onEditRecord: (VaccineRecord) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(0) }
    val doneCount = records.count { it.isCompleted }
    val nextRec = records.filter { !it.isCompleted }.minByOrNull { try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: Long.MAX_VALUE } catch (_: Exception) { Long.MAX_VALUE } }
    val daysLeft = nextRec?.let { try { TimeUnit.MILLISECONDS.toDays((SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0) } catch (_: Exception) { null } }
    val filtered = records.filter { r -> (when (filterTab) { 1 -> r.isCompleted; 2 -> !r.isCompleted; else -> true }) && (query.isBlank() || r.vaccineName.contains(query, true) || r.diseaseName.contains(query, true)) }

    LazyColumn(modifier = Modifier.padding(pad).padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ChildSelectorRow(children, selectedChild?.id, onSelectChild, onAddChild, onDeleteChild) }
        selectedChild?.let { child -> item { ChildInfoCard(child, onPickAvatar, onEditChild) } }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Insights, null, Modifier.size(20.dp), tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Tiến độ: Đã tiêm $doneCount / ${records.size} mũi", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 12.5.sp, maxLines = 1)
                        if (nextRec != null && daysLeft != null) Text("Sắp tới: ${nextRec.vaccineName} (${nextRec.dateAdministered} - còn $daysLeft ngày)", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color(0xFFE65100))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Tìm tên vắc-xin hoặc bệnh...", fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Search, null, Modifier.size(18.dp)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = filterTab == 0, onClick = { filterTab = 0 }, modifier = Modifier.weight(1f), label = { Text("Tất cả (${records.size})", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                    FilterChip(selected = filterTab == 1, onClick = { filterTab = 1 }, modifier = Modifier.weight(1f), label = { Text("Đã tiêm ($doneCount)", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                    FilterChip(selected = filterTab == 2, onClick = { filterTab = 2 }, modifier = Modifier.weight(1f), label = { Text("Sắp tới (${records.size - doneCount})", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) })
                }
            }
        }
        items(filtered) { r ->
            Card(colors = CardDefaults.cardColors(containerColor = if (r.isCompleted) Color.White else Color(0xFFFFF3E0)), modifier = Modifier.fillMaxWidth().clickable { onEditRecord(r) }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${r.vaccineName} (${r.doseNumber})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Phòng bệnh: ${r.diseaseName}", fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Ngày: ${r.dateAdministered} | ${r.facility}", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (r.note.isNotBlank()) Text("Ghi chú: ${r.note}", fontSize = 12.sp, color = Color(0xFFD81B60))
                    }
                    Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, tint = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100))
                }
            }
        }
    }
}
