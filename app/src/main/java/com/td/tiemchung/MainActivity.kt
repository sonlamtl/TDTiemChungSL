package com.td.tiemchung

import android.content.*
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.td.tiemchung.data.*
import com.td.tiemchung.utils.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AutoRequestPermissions()
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("td_vaccine", Context.MODE_PRIVATE) }
            val themeOptions = listOf(Color(0xFFD81B60), Color(0xFF1565C0), Color(0xFF00897B), Color(0xFF6A1B9A))
            var themeIdx by remember { mutableStateOf(prefs.getInt("theme_idx", 0).coerceIn(0, themeOptions.lastIndex)) }
            val primaryColor = themeOptions[themeIdx]

            var children by remember { mutableStateOf(AppStorage.loadChildren(context)) }
            var selectedId by remember { mutableStateOf(children.firstOrNull()?.id ?: 1) }
            var allRecords by remember { mutableStateOf(AppStorage.loadRecords(context)) }
            var allGrowth by remember { mutableStateOf(GrowthStorage.load(context)) }
            var showEditChild by remember { mutableStateOf(false) }
            var childToDelete by remember { mutableStateOf<ChildProfile?>(null) }
            var editingRecord by remember { mutableStateOf<VaccineRecord?>(null) }
            var recordToDelete by remember { mutableStateOf<VaccineRecord?>(null) }
            var showEditRecord by remember { mutableStateOf(false) }
            var defaultCompletedMode by remember { mutableStateOf(true) }

            fun scheduleSmartReminders(childName: String, rec: VaccineRecord) {
                if (rec.isCompleted) return
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val targetDate = try { sdf.parse(rec.dateAdministered) } catch (_: Exception) { null } ?: return
                listOf(0 to "", 3 to " (Còn 3 ngày)", 7 to " (Còn 7 ngày)").forEachIndexed { idx, (daysBefore, suffix) ->
                    val cal = Calendar.getInstance().apply { time = targetDate; add(Calendar.DAY_OF_YEAR, -daysBefore) }
                    if (cal.timeInMillis >= System.currentTimeMillis() - 86400000L) {
                        AlarmScheduler.scheduleReminder(context, rec.id * 10 + idx + 100, childName, rec.vaccineName + suffix, sdf.format(cal.time))
                    }
                }
            }

            val selectedChild = children.find { it.id == selectedId } ?: children.firstOrNull()
            val childRecords = allRecords.filter { it.childId == selectedChild?.id }
            val childGrowth = allGrowth.filter { it.childId == selectedChild?.id }

            val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null && selectedChild != null) {
                    try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
                    val u = children.map { if (it.id == selectedChild.id) it.copy(avatarUri = uri.toString()) else it }.toMutableList()
                    children = u; AppStorage.saveChildren(context, u)
                }
            }
            val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> uri?.let { BackupHelper.exportJson(context, it) } }
            val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                uri?.let { BackupHelper.importJson(context, it) { c, r, g -> children = c; allRecords = r; allGrowth = g; selectedId = c.first().id } }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TD Tiêm Chủng SL", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryColor),
                        actions = {
                            IconButton(onClick = { val next = (themeIdx + 1) % themeOptions.size; themeIdx = next; prefs.edit().putInt("theme_idx", next).apply() }) { Icon(Icons.Default.Palette, "Đổi màu", tint = Color.White) }
                            IconButton(onClick = { backupLauncher.launch("SaoLuu_TiemChung_SL.json") }) { Icon(Icons.Default.CloudUpload, "Sao lưu", tint = Color.White) }
                            IconButton(onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }) { Icon(Icons.Default.CloudDownload, "Khôi phục", tint = Color.White) }
                            IconButton(onClick = { selectedChild?.let { PdfExporter.exportAndPreviewPdf(context, it, childRecords, childGrowth) } }) { Icon(Icons.Default.PictureAsPdf, "PDF", tint = Color.White) }
                        }
                    )
                },
                bottomBar = {
                    Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { editingRecord = null; defaultCompletedMode = true; showEditRecord = true }, colors = ButtonDefaults.buttonColors(containerColor = primaryColor), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Mũi đã tiêm", fontSize = 13.sp)
                        }
                        Button(onClick = { editingRecord = null; defaultCompletedMode = false; showEditRecord = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.AlarmAdd, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Mũi tiêm nhắc", fontSize = 13.sp)
                        }
                    }
                }
            ) { pad ->
                MainVaccinationBody(
                    pad = pad, children = children, selectedChild = selectedChild, records = childRecords, allGrowth = allGrowth, themeColor = primaryColor,
                    onGrowthChanged = { allGrowth = it }, onSelectChild = { selectedId = it },
                    onAddChild = {
                        val nextId = (children.maxOfOrNull { it.id } ?: 1) + 1
                        val u = (children + ChildProfile(nextId, "BÉ THỨ $nextId", "01/01/2026", "Nữ", "NEW-00$nextId", "", "Chơn Thành, Đồng Nai", "0866.493.193")).toMutableList()
                        children = u; selectedId = nextId; AppStorage.saveChildren(context, u)
                    },
                    onDeleteChild = { del -> childToDelete = del }, onPickAvatar = { avatarPicker.launch(arrayOf("image/*")) },
                    onEditChild = { showEditChild = true }, onEditRecord = { r -> editingRecord = r; defaultCompletedMode = r.isCompleted; showEditRecord = true }
                )
            }

            childToDelete?.let { del ->
                AlertDialog(
                    onDismissRequest = { childToDelete = null }, title = { Text("Xác nhận xóa hồ sơ") },
                    text = { Text("Bạn có chắc muốn xóa hồ sơ của ${del.fullName} và toàn bộ lịch sử tiêm của bé này không?") },
                    confirmButton = {
                        Button(colors = ButtonDefaults.buttonColors(containerColor = Color.Red), onClick = {
                            val uC = children.filter { it.id != del.id }.toMutableList(); val uR = allRecords.filter { it.childId != del.id }.toMutableList(); val uG = allGrowth.filter { it.childId != del.id }.toMutableList()
                            children = uC; allRecords = uR; allGrowth = uG; if (selectedId == del.id) selectedId = uC.first().id
                            AppStorage.saveChildren(context, uC); AppStorage.saveRecords(context, uR); GrowthStorage.save(context, uG); childToDelete = null
                        }) { Text("Xóa") }
                    },
                    dismissButton = { TextButton(onClick = { childToDelete = null }) { Text("Hủy") } }
                )
            }
            recordToDelete?.let { delRec ->
                AlertDialog(
                    onDismissRequest = { recordToDelete = null },
                    title = { Text("Xác nhận xóa mũi tiêm") },
                    text = { Text("Bạn có chắc muốn xóa mũi tiêm \"${delRec.vaccineName}\" (ngày ${delRec.dateAdministered}) không?") },
                    confirmButton = {
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            onClick = {
                                val u = allRecords.filter { it.id != delRec.id }.toMutableList()
                                allRecords = u
                                AppStorage.saveRecords(context, u)
                                recordToDelete = null
                                showEditRecord = false
                            }
                        ) { Text("Xóa") }
                    },
                    dismissButton = {
                        TextButton(onClick = { recordToDelete = null }) { Text("Hủy") }
                    }
                )
            }

            if (showEditChild && selectedChild != null) {
                EditChildDialog(selectedChild, children.size > 1, { showEditChild = false }, { upd -> val u = children.map { if (it.id == upd.id) upd else it }.toMutableList(); children = u; AppStorage.saveChildren(context, u); showEditChild = false }, { childToDelete = selectedChild; showEditChild = false })
            }

            if (showEditRecord && selectedChild != null) {
                EditVaccineDialog(
                    childId = selectedChild.id,
                    record = editingRecord,
                    defaultCompleted = defaultCompletedMode,
                    nextId = (allRecords.maxOfOrNull { it.id } ?: 0) + 1,
                    onDismiss = { showEditRecord = false },
                    onSave = { rec ->
                        val u = if (editingRecord == null) (allRecords + rec).toMutableList() else allRecords.map { if (it.id == rec.id) rec else it }.toMutableList()
                        allRecords = u
                        AppStorage.saveRecords(context, u)
                        scheduleSmartReminders(selectedChild.fullName, rec)
                        showEditRecord = false
                    },
                    onDelete = {
                        recordToDelete = editingRecord
                    }
                )
            }
        }
    }
}
