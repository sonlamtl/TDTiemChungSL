package com.td.tiemchung

import android.content.Intent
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

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AutoRequestPermissions()
            val context = LocalContext.current
            var children by remember { mutableStateOf(AppStorage.loadChildren(context)) }
            var selectedId by remember { mutableStateOf(children.firstOrNull()?.id ?: 1) }
            var allRecords by remember { mutableStateOf(AppStorage.loadRecords(context)) }
            var allGrowth by remember { mutableStateOf(GrowthStorage.load(context)) }
            var showEditChild by remember { mutableStateOf(false) }
            var childToDelete by remember { mutableStateOf<ChildProfile?>(null) }
            var editingRecord by remember { mutableStateOf<VaccineRecord?>(null) }
            var showEditRecord by remember { mutableStateOf(false) }
            var defaultCompletedMode by remember { mutableStateOf(true) }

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
            val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
                uri?.let { BackupHelper.exportJson(context, it) }
            }
            val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                uri?.let {
                    BackupHelper.importJson(context, it) { c, r, g ->
                        children = c
                        allRecords = r
                        allGrowth = g
                        selectedId = c.first().id
                    }
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TD Tiêm Chủng SL", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFD81B60)),
                        actions = {
                            IconButton(onClick = { backupLauncher.launch("SaoLuu_TiemChung_SL.json") }) { Icon(Icons.Default.CloudUpload, "Sao lưu", tint = Color.White) }
                            IconButton(onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }) { Icon(Icons.Default.CloudDownload, "Khôi phục", tint = Color.White) }
                            IconButton(onClick = { selectedChild?.let { PdfExporter.exportAndPreviewPdf(context, it, childRecords, childGrowth) } }) { Icon(Icons.Default.PictureAsPdf, "PDF", tint = Color.White) }
                        }
                    )
                },
                bottomBar = {
                    Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { editingRecord = null; defaultCompletedMode = true; showEditRecord = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60)), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.CheckCircle, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Mũi đã tiêm", fontSize = 13.sp)
                        }
                        Button(onClick = { editingRecord = null; defaultCompletedMode = false; showEditRecord = true }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)), modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.AlarmAdd, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Mũi tiêm nhắc", fontSize = 13.sp)
                        }
                    }
                }
            ) { pad ->
                MainVaccinationBody(
                    pad = pad, children = children, selectedChild = selectedChild, records = childRecords,
                    allGrowth = allGrowth,
                    onGrowthChanged = { allGrowth = it },
                    onSelectChild = { selectedId = it },
                    onAddChild = {
                        val nextId = (children.maxOfOrNull { it.id } ?: 1) + 1
                        val u = (children + ChildProfile(nextId, "BÉ THỨ $nextId", "01/01/2026", "Nữ", "NEW-00$nextId", "", "Chơn Thành, Đồng Nai", "0866.493.193")).toMutableList()
                        children = u; selectedId = nextId; AppStorage.saveChildren(context, u)
                    },
                    onDeleteChild = { del -> childToDelete = del },
                    onPickAvatar = { avatarPicker.launch(arrayOf("image/*")) },
                    onEditChild = { showEditChild = true },
                    onEditRecord = { r -> editingRecord = r; defaultCompletedMode = r.isCompleted; showEditRecord = true }
                )
            }

            childToDelete?.let { del ->
                AlertDialog(
                    onDismissRequest = { childToDelete = null },
                    title = { Text("Xác nhận xóa hồ sơ") },
                    text = { Text("Bạn có chắc muốn xóa hồ sơ của ${del.fullName} và toàn bộ lịch sử tiêm của bé này không?") },
                    confirmButton = {
                        Button(colors = ButtonDefaults.buttonColors(containerColor = Color.Red), onClick = {
                            val uC = children.filter { it.id != del.id }.toMutableList()
                            val uR = allRecords.filter { it.childId != del.id }.toMutableList()
                            val uG = allGrowth.filter { it.childId != del.id }.toMutableList()
                            children = uC; allRecords = uR; allGrowth = uG
                            if (selectedId == del.id) selectedId = uC.first().id
                            AppStorage.saveChildren(context, uC); AppStorage.saveRecords(context, uR); GrowthStorage.save(context, uG)
                            childToDelete = null
                        }) { Text("Xóa") }
                    },
                    dismissButton = { TextButton(onClick = { childToDelete = null }) { Text("Hủy") } }
                )
            }

            if (showEditChild && selectedChild != null) {
                EditChildDialog(
                    child = selectedChild, canDelete = children.size > 1, onDismiss = { showEditChild = false },
                    onSave = { upd -> val u = children.map { if (it.id == upd.id) upd else it }.toMutableList(); children = u; AppStorage.saveChildren(context, u); showEditChild = false },
                    onDelete = { childToDelete = selectedChild; showEditChild = false }
                )
            }
            if (showEditRecord && selectedChild != null) {
                EditVaccineDialog(
                    childId = selectedChild.id, record = editingRecord, defaultCompleted = defaultCompletedMode, nextId = (allRecords.maxOfOrNull { it.id } ?: 0) + 1, onDismiss = { showEditRecord = false },
                    onSave = { rec -> val u = if (editingRecord == null) (allRecords + rec).toMutableList() else allRecords.map { if (it.id == rec.id) rec else it }.toMutableList(); allRecords = u; AppStorage.saveRecords(context, u); if (!rec.isCompleted) AlarmScheduler.scheduleReminder(context, rec.id + 100, selectedChild.fullName, rec.vaccineName, rec.dateAdministered); showEditRecord = false },
                    onDelete = { val u = allRecords.filter { it.id != editingRecord!!.id }.toMutableList(); allRecords = u; AppStorage.saveRecords(context, u); showEditRecord = false }
                )
            }
        }
    }
}
