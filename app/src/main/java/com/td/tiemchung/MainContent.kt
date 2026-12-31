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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@Composable
fun MainVaccinationBody(
    pad: PaddingValues, children: List<ChildProfile>, selectedChild: ChildProfile?,
    records: List<VaccineRecord>, allGrowth: List<GrowthRecord>,
    onGrowthChanged: (MutableList<GrowthRecord>) -> Unit,
    onSelectChild: (Int) -> Unit, onAddChild: () -> Unit,
    onDeleteChild: (ChildProfile) -> Unit, onPickAvatar: () -> Unit,
    onEditChild: () -> Unit, onEditRecord: (VaccineRecord) -> Unit
) {
    val ctx = LocalContext.current
    var query by remember { mutableStateOf("") }
    var filterTab by remember { mutableStateOf(0) }
    var showAddGrowth by remember { mutableStateOf(false) }

    val childGrowth = allGrowth.filter { it.childId == selectedChild?.id }
    val latestGrowth = childGrowth.maxWithOrNull(
        compareBy<GrowthRecord> {
            try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.date)?.time ?: 0L } catch (_: Exception) { 0L }
        }.thenBy { it.id }
    )

    val doneCount = records.count { it.isCompleted }
    val nextRec = records.filter { !it.isCompleted }.minByOrNull { try { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: Long.MAX_VALUE } catch (_: Exception) { Long.MAX_VALUE } }
    val daysLeft = nextRec?.let { try { TimeUnit.MILLISECONDS.toDays((SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(it.dateAdministered)?.time ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0) } catch (_: Exception) { null } }
    val filtered = records.filter { r -> (when (filterTab) { 1 -> r.isCompleted; 2 -> !r.isCompleted; else -> true }) && (query.isBlank() || r.vaccineName.contains(query, true) || r.diseaseName.contains(query, true)) }

    LazyColumn(modifier = Modifier.padding(pad).padding(horizontal = 14.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { ChildSelectorRow(children, selectedChild?.id, onSelectChild, onAddChild, onDeleteChild) }
        selectedChild?.let { child ->
            item {
                ChildInfoCard(
                    child = child,
                    onPickAvatar = onPickAvatar,
                    onEdit = onEditChild,
                    latestWeight = latestGrowth?.weight,
                    latestHeight = latestGrowth?.height
                )
            }
            item {
                GrowthTrackerCard(
                    records = childGrowth,
                    onAddClick = { showAddGrowth = true },
                    onDeleteItem = { del ->
                        val u = allGrowth.filter { it.id != del.id }.toMutableList()
                        onGrowthChanged(u)
                        GrowthStorage.save(ctx, u)
                    },
                    onUpdateItem = { updated ->
                        val u = allGrowth.map { if (it.id == updated.id) updated else it }.toMutableList()
                        onGrowthChanged(u)
                        GrowthStorage.save(ctx, u)
                    }
                )
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)), border = BorderStroke(1.dp, Color(0xFFA5D6A7)), modifier = Modifier.fillMaxWidth()) {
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
                    val tabs = listOf(Triple("Tất cả (${records.size})", Color(0xFFD81B60), Color(0xFFFCE4EC)), Triple("Đã tiêm ($doneCount)", Color(0xFF2E7D32), Color(0xFFE8F5E9)), Triple("Sắp tới (${records.size - doneCount})", Color(0xFFE65100), Color(0xFFFFF3E0)))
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
                        Text("${r.dateAdministered} | ${r.facility}", fontSize = 11.5.sp, color = Color(0xFF555555), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        if (r.note.isNotBlank()) Text("Ghi chú: ${r.note}", fontSize = 11.5.sp, color = Color(0xFFD81B60), fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                    Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, Modifier.size(22.dp), tint = accent)
                }
            }
        }
    }

    if (showAddGrowth && selectedChild != null) {
        AddGrowthDialog(
            childId = selectedChild.id,
            nextId = (allGrowth.maxOfOrNull { it.id } ?: 0) + 1,
            onDismiss = { showAddGrowth = false },
            onSave = { rec ->
                val u = (allGrowth + rec).toMutableList()
                onGrowthChanged(u)
                GrowthStorage.save(ctx, u)
                showAddGrowth = false
            }
        )
    }
}
