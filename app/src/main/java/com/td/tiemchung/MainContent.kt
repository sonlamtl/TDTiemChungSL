package com.td.tiemchung

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.td.tiemchung.data.*

@Composable
fun MainVaccinationBody(
    pad: PaddingValues,
    children: List<ChildProfile>,
    selectedChild: ChildProfile?,
    records: List<VaccineRecord>,
    onSelectChild: (Int) -> Unit,
    onAddChild: () -> Unit,
    onPickAvatar: () -> Unit,
    onEditChild: () -> Unit,
    onEditRecord: (VaccineRecord) -> Unit
) {
    LazyColumn(modifier = Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                items(children) { c ->
                    FilterChip(selected = c.id == selectedChild?.id, onClick = { onSelectChild(c.id) }, shape = RoundedCornerShape(20.dp), label = { Text(c.fullName, fontSize = 13.sp, maxLines = 1) })
                }
                item {
                    AssistChip(
                        onClick = onAddChild, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFFD81B60)),
                        leadingIcon = { Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = Color(0xFFD81B60)) },
                        label = { Text("Thêm bé", fontSize = 13.sp, color = Color(0xFFD81B60)) }
                    )
                }
            }
        }
        selectedChild?.let { child ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White).border(2.dp, Color(0xFFD81B60), CircleShape).clickable { onPickAvatar() }, contentAlignment = Alignment.Center) {
                            if (child.avatarUri != null) AsyncImage(model = child.avatarUri, contentDescription = "Avatar", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            else Icon(Icons.Default.AddAPhoto, "Ảnh", tint = Color(0xFFD81B60))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(child.fullName, fontWeight = FontWeight.Bold, color = Color(0xFFD81B60))
                            Text("Ngày sinh: ${child.dob} | ${child.gender}")
                            Text("Mã TCQG: ${child.nationalImmunizationId}")
                            Text("Địa chỉ: ${child.address}")
                        }
                        IconButton(onClick = onEditChild) { Icon(Icons.Default.Edit, "Sửa", tint = Color(0xFFD81B60)) }
                    }
                }
            }
        }
        items(records) { r ->
            Card(colors = CardDefaults.cardColors(containerColor = if (r.isCompleted) Color.White else Color(0xFFFFF3E0)), modifier = Modifier.fillMaxWidth().clickable { onEditRecord(r) }) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${r.vaccineName} (${r.doseNumber})", fontWeight = FontWeight.Bold)
                        Text("Phòng bệnh: ${r.diseaseName}")
                        Text("Ngày: ${r.dateAdministered} | ${r.facility}")
                    }
                    Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, tint = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100))
                }
            }
        }
    }
}
