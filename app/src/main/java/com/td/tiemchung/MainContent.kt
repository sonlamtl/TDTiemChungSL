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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.td.tiemchung.data.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun MainVaccinationBody(
    pad: PaddingValues, children: List<ChildProfile>, selectedChild: ChildProfile?,
    records: List<VaccineRecord>, onSelectChild: (Int) -> Unit, onAddChild: () -> Unit,
    onPickAvatar: () -> Unit, onEditChild: () -> Unit, onEditRecord: (VaccineRecord) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(0) } // 0: Tat ca, 1: Da tiem, 2: Sap toi

    val doneCount = records.count { it.isCompleted }
    val nextRec = records.filter { !it.isCompleted }.minByOrNull {
        try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: Long.MAX_VALUE } catch (_: Exception) { Long.MAX_VALUE }
    }
    val daysLeft = nextRec?.let {
        try {
            val diff = (SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: 0L) - System.currentTimeMillis()
            TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0)
        } catch (_: Exception) { null }
    }

    val filtered = records.filter { r ->
        val matchTab = when (filterTab) { 1 -> r.isCompleted; 2 -> !r.isCompleted; else -> true }
        val matchQ = query.isBlank() || r.vaccineName.contains(query, true) || r.diseaseName.contains(query, true)
        matchTab && matchQ
    }

    LazyColumn(modifier = Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                items(children) { c -> FilterChip(selected = c.id == selectedChild?.id, onClick = { onSelectChild(c.id) }, shape = RoundedCornerShape(20.dp), label = { Text(c.fullName, fontSize = 13.sp, maxLines = 1) }) }
                item { AssistChip(onClick = onAddChild, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFFD81B60)), leadingIcon = { Icon(Icons.Default.PersonAdd, null, Modifier.size(16.dp), tint = Color(0xFFD81B60)) }, label = { Text("Thêm bé", fontSize = 13.sp, color = Color(0xFFD81B60)) }) }
            }
        }
        selectedChild?.let { child ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(62.dp).clip(CircleShape).background(Color.White).border(2.dp, Color(0xFFD81B60), CircleShape).clickable { onPickAvatar() }, contentAlignment = Alignment.Center) {
                            if (child.avatarUri != null) AsyncImage(model = child.avatarUri, contentDescription = "Avatar", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Icon(Icons.Default.AddAPhoto, "Ảnh", tint = Color(0xFFD81B60))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(child.fullName, fontWeight = FontWeight.Bold, color = Color(0xFFD81B60))
                            Text("Ngày sinh: ${child.dob} | Giới tính: ${child.gender}", fontSize = 13.sp)
                            Text("Cân nặng: ${child.weight} | Cao: ${child.height}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Mã TCQG: ${child.nationalImmunizationId}", fontSize = 13.sp)
                            Text("Địa chỉ: ${child.address}", fontSize = 13.sp)
                        }
                        IconButton(onClick = onEditChild) { Icon(Icons.Default.Edit, "Sửa", tint = Color(0xFFD81B60)) }
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Insights, null, tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Tiến độ: Đã tiêm $doneCount / ${records.size} mũi", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 13.sp)
                        if (nextRec != null && daysLeft != null) Text("Sắp tới: ${nextRec.vaccineName} (${nextRec.dateAdministered} - còn $daysLeft ngày)", fontSize = 12.sp, color = Color(0xFFE65100))
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Tìm tên vắc-xin hoặc bệnh...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = filterTab == 0, onClick = { filterTab = 0 }, label = { Text("Tất cả (${records.size})") })
                    FilterChip(selected = filterTab == 1, onClick = { filterTab = 1 }, label = { Text("Đã tiêm ($doneCount)") })
                    FilterChip(selected = filterTab == 2, onClick = { filterTab = 2 }, label = { Text("Sắp tới (${records.size - doneCount})") })
                }
            }
        }
        items(filtered) { r ->
            Card(colors = CardDefaults.cardColors(containerColor = if (r.isCompleted) Color.White else Color(0xFFFFF3E0)), modifier = Modifier.fillMaxWidth().clickable { onEditRecord(r) }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${r.vaccineName} (${r.doseNumber})", fontWeight = FontWeight.Bold)
                        Text("Phòng bệnh: ${r.diseaseName}", fontSize = 13.sp)
                        Text("Ngày: ${r.dateAdministered} | ${r.facility}", fontSize = 13.sp)
                        if (r.note.isNotBlank()) Text("Ghi chú: ${r.note}", fontSize = 12.sp, color = Color(0xFFD81B60))
                    }
                    Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, tint = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100))
                }
            }
        }
    }
}
