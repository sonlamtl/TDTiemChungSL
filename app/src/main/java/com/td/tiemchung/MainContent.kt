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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainVaccinationBody(
    pad: PaddingValues, children: List<ChildProfile>, selectedChild: ChildProfile?,
    records: List<VaccineRecord>, allGrowth: List<GrowthRecord>, themeColor: Color = Color(0xFFD81B60),
    onGrowthChanged: (MutableList<GrowthRecord>) -> Unit, onSelectChild: (Int) -> Unit,
    onAddChild: () -> Unit, onDeleteChild: (ChildProfile) -> Unit,
    onPickAvatar: () -> Unit, onEditChild: () -> Unit, onEditRecord: (VaccineRecord) -> Unit
) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(0) }
    var showAddGrowth by remember { mutableStateOf(false) }
    var showProgressDetail by remember { mutableStateOf(false) }

    val childGrowth = allGrowth.filter { it.childId == selectedChild?.id }
    val latestGrowth = childGrowth.maxWithOrNull(compareBy<GrowthRecord> { try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.date)?.time ?: 0L } catch (_: Exception) { 0L } }.thenBy { it.id })
    val doneList = records.filter { it.isCompleted }
    val upcomingList = records.filter { !it.isCompleted }.sortedBy { try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: Long.MAX_VALUE } catch (_: Exception) { Long.MAX_VALUE } }
    val doneCount = doneList.size
    val nextRec = upcomingList.firstOrNull()
    val daysLeft = nextRec?.let { try { TimeUnit.MILLISECONDS.toDays((SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0) } catch (_: Exception) { null } }
    val filtered = records.filter { r -> (when (filterTab) { 1 -> r.isCompleted; 2 -> !r.isCompleted; else -> true }) && (query.isBlank() || r.vaccineName.contains(query, true) || r.diseaseName.contains(query, true)) }
    val moneyFmt = remember { NumberFormat.getNumberInstance(Locale("vi", "VN")) }
    val totalSpent = doneList.sumOf { it.cost }
    val totalUpcomingCost = upcomingList.sumOf { it.cost }

    LazyColumn(modifier = Modifier.padding(pad).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ChildSelectorRow(children, selectedChild?.id, onSelectChild, onAddChild, onDeleteChild) }
        selectedChild?.let { child ->
            item { ChildInfoCard(child, onPickAvatar, onEditChild, latestWeight = latestGrowth?.weight, latestHeight = latestGrowth?.height) }
            item {
                GrowthTrackerCard(
                    records = childGrowth, onAddClick = { showAddGrowth = true },
                    onDeleteItem = { del -> val u = allGrowth.filter { it.id != del.id }.toMutableList(); onGrowthChanged(u); GrowthStorage.save(ctx, u) },
                    onUpdateItem = { upd -> val u = allGrowth.map { if (it.id == upd.id) upd else it }.toMutableList(); onGrowthChanged(u); GrowthStorage.save(ctx, u) }
                )
            }
        }
        item {
            Card(onClick = { showProgressDetail = true }, colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), border = BorderStroke(1.dp, Color(0xFFA5D6A7)), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Insights, null, Modifier.size(20.dp), tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tiến độ: Đã tiêm $doneCount / ${records.size} mũi", fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20), fontSize = 12.5.sp, maxLines = 1)
                        if (nextRec != null && daysLeft != null) Text("Sắp tới: ${nextRec.vaccineName} (${nextRec.dateAdministered} - còn $daysLeft ngày)", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color(0xFFE65100))
                    }
                    Icon(Icons.Default.ChevronRight, "Chi tiết", Modifier.size(18.dp), tint = Color(0xFF2E7D32))
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Tìm tên vắc-xin hoặc bệnh...", fontSize = 13.sp) }, leadingIcon = { Icon(Icons.Default.Search, null, Modifier.size(18.dp)) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val tabs = listOf(Triple("Tất cả (${records.size})", themeColor, themeColor.copy(alpha = 0.12f)), Triple("Đã tiêm ($doneCount)", Color(0xFF2E7D32), Color(0xFFE8F5E9)), Triple("Sắp tới (${records.size - doneCount})", Color(0xFFE65100), Color(0xFFFFF3E0)))
                    tabs.forEachIndexed { idx, (label, dark, light) ->
                        FilterChip(selected = filterTab == idx, onClick = { filterTab = idx }, modifier = Modifier.weight(1f), colors = FilterChipDefaults.filterChipColors(containerColor = light, labelColor = dark, selectedContainerColor = dark, selectedLabelColor = Color.White), border = BorderStroke(1.dp, dark.copy(alpha = 0.5f)), label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) })
                    }
                }
            }
        }
        items(filtered) { r ->
            val bg = if (r.isCompleted) Color(0xFFF1F8E9) else Color(0xFFFFF3E0)
            val accent = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100)
            Card(colors = CardDefaults.cardColors(containerColor = bg), border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { onEditRecord(r) }) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(22.dp))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${r.vaccineName} • ${r.doseNumber}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        Text(r.diseaseName, fontSize = 12.sp, color = Color(0xFF333333), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        val costStr = if (r.cost > 0L) " | ${moneyFmt.format(r.cost)}đ" else ""
                        Text("${r.dateAdministered} | ${r.facility}$costStr", fontSize = 11.5.sp, color = Color(0xFF555555), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        if (r.note.isNotBlank()) Text("Ghi chú: ${r.note}", fontSize = 11.5.sp, color = themeColor, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                    Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, Modifier.size(22.dp), tint = accent)
                }
            }
        }
    }

    if (showProgressDetail) {
        val percent = if (records.isEmpty()) 0 else (doneCount * 100 / records.size)
        AlertDialog(
            onDismissRequest = { showProgressDetail = false },
            title = { Text("Tổng quan tiến độ & Chi phí", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Hoàn thành: $doneCount / ${records.size} mũi ($percent%)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1B5E20))
                            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFC8E6C9))) { Box(Modifier.fillMaxWidth(percent / 100f).fillMaxHeight().background(Color(0xFF2E7D32))) }
                            Text("• Số mũi đã tiêm: $doneCount mũi | Sắp tới: ${upcomingList.size} mũi", fontSize = 12.sp)
                        }
                    }
                    Surface(color = Color(0xFFFFF8E1), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Thống kê chi phí tiêm chủng", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFF57F17))
                            Text("• Đã chi trả: ${moneyFmt.format(totalSpent)} VNĐ", fontSize = 12.sp)
                            Text("• Dự kiến sắp tới: ${moneyFmt.format(totalUpcomingCost)} VNĐ", fontSize = 12.sp)
                            Text("• Tổng cộng: ${moneyFmt.format(totalSpent + totalUpcomingCost)} VNĐ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(color = Color(0xFFE3F2FD), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Lịch nhắc thông minh (7 - 3 - 0 ngày)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0D47A1))
                            if (upcomingList.isEmpty()) Text("Bé đã hoàn thành tất cả các mũi tiêm!", fontSize = 12.sp)
                            else upcomingList.forEach { u ->
                                val dLeft = try { TimeUnit.MILLISECONDS.toDays((SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(u.dateAdministered)?.time ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0) } catch (_: Exception) { null }
                                Text("• ${u.vaccineName} (${u.doseNumber}): ${u.dateAdministered}${if (dLeft != null) " (còn $dLeft ngày)" else ""}", fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = { Button(colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)), onClick = { showProgressDetail = false }) { Text("Đóng") } }
        )
    }

    if (showAddGrowth && selectedChild != null) {
        AddGrowthDialog(selectedChild.id, (allGrowth.maxOfOrNull { it.id } ?: 0) + 1, onDismiss = { showAddGrowth = false }) { rec ->
            val u = (allGrowth + rec).toMutableList(); onGrowthChanged(u); GrowthStorage.save(ctx, u); showAddGrowth = false
        }
    }
}
