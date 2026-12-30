package com.td.tiemchung

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.td.tiemchung.data.*
import com.td.tiemchung.utils.AlarmScheduler
import com.td.tiemchung.utils.PdfExporter

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = AppStorage(applicationContext)

        setContent {
            val context = LocalContext.current
            var children by remember { mutableStateOf(storage.getChildren().toList()) }
            var selectedChildId by remember { mutableStateOf(children.firstOrNull()?.id ?: 1) }
            var allRecords by remember { mutableStateOf(storage.getRecords().toList()) }

            val selectedChild = children.find { it.id == selectedChildId } ?: children.first()
            val childRecords = allRecords.filter { it.childId == selectedChild.id }

            var showEditChildDialog by remember { mutableStateOf(false) }
            var editingRecord by remember { mutableStateOf<VaccineRecord?>(null) }
            var showAddRecordDialog by remember { mutableStateOf(false) }

            val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null) {
                    try {
                        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    } catch (_: Exception) {}
                    val updatedList = children.map {
                        if (it.id == selectedChild.id) it.copy(avatarUri = uri.toString()) else it
                    }
                    storage.saveChildren(updatedList)
                    children = updatedList
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TD Tiêm Chủng SL", fontWeight = FontWeight.Bold, color = Color.White) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFD81B60)),
                        actions = {
                            IconButton(onClick = { PdfExporter.exportToPdf(context, selectedChild, childRecords) }) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "Xuất PDF", tint = Color.White)
                            }
                        }
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { editingRecord = null; showAddRecordDialog = true },
                        containerColor = Color(0xFFD81B60),
                        contentColor = Color.White,
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("Thêm mũi tiêm") }
                    )
                }
            ) { pad ->
                LazyColumn(modifier = Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            children.forEach { c ->
                                FilterChip(
                                    selected = c.id == selectedChild.id,
                                    onClick = { selectedChildId = c.id },
                                    label = { Text(c.fullName) }
                                )
                            }
                            AssistChip(
                                onClick = {
                                    val nextId = (children.maxOfOrNull { it.id } ?: 0) + 1
                                    val newChild = ChildProfile(
                                        id = nextId,
                                        fullName = "BÉ THỨ $nextId",
                                        dob = "01/01/2026",
                                        gender = "Nữ",
                                        recordCode = "NEW-00$nextId",
                                        nationalImmunizationId = "",
                                        address = "Chơn Thành, Đồng Nai",
                                        phoneNumber = "0866.493.193"
                                    )
                                    val updated = children + newChild
                                    storage.saveChildren(updated)
                                    children = updated
                                    selectedChildId = nextId
                                },
                                label = { Text("+ Thêm bé 2, 3") }
                            )
                        }
                    }

                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(2.dp, Color(0xFFD81B60), CircleShape)
                                        .clickable { avatarPicker.launch(arrayOf("image/*")) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selectedChild.avatarUri != null) {
                                        AsyncImage(
                                            model = selectedChild.avatarUri,
                                            contentDescription = "Avatar",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Default.AddAPhoto, contentDescription = "Chọn ảnh", tint = Color(0xFFD81B60))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(selectedChild.fullName, fontWeight = FontWeight.Bold, color = Color(0xFFD81B60))
                                    Text("Ngày sinh: ${selectedChild.dob} | Giới tính: ${selectedChild.gender}")
                                    Text("Mã TCQG: ${selectedChild.nationalImmunizationId}")
                                    Text("Địa chỉ: ${selectedChild.address}")
                                }
                                IconButton(onClick = { showEditChildDialog = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = Color(0xFFD81B60))
                                }
                            }
                        }
                    }

                    items(childRecords) { r ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = if (r.isCompleted) Color.White else Color(0xFFFFF3E0)),
                            modifier = Modifier.fillMaxWidth().clickable { editingRecord = r; showAddRecordDialog = true }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${r.vaccineName} (${r.doseNumber})", fontWeight = FontWeight.Bold)
                                    Text("Phòng bệnh: ${r.diseaseName}")
                                    Text("Ngày: ${r.dateAdministered} | ${r.facility}")
                                }
                                Icon(
                                    if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100)
                                )
                            }
                        }
                    }
                }
            }

            if (showEditChildDialog) {
                var name by remember { mutableStateOf(selectedChild.fullName) }
                var dob by remember { mutableStateOf(selectedChild.dob) }
                var gender by remember { mutableStateOf(selectedChild.gender) }
                var nationalId by remember { mutableStateOf(selectedChild.nationalImmunizationId) }
                var address by remember { mutableStateOf(selectedChild.address) }
                AlertDialog(
                    onDismissRequest = { showEditChildDialog = false },
                    title = { Text("Chỉnh sửa thông tin bé") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên bé") })
                            OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Ngày sinh (dd/MM/yyyy)") })
                            OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Giới tính") })
                            OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("Mã TCQG") })
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") })
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val updatedList = children.map {
                                if (it.id == selectedChild.id) it.copy(fullName = name, dob = dob, gender = gender, nationalImmunizationId = nationalId, address = address) else it
                            }
                            storage.saveChildren(updatedList)
                            children = updatedList
                            showEditChildDialog = false
                        }) { Text("Lưu") }
                    }
                )
            }

            if (showAddRecordDialog) {
                var vaccine by remember { mutableStateOf(editingRecord?.vaccineName ?: "") }
                var disease by remember { mutableStateOf(editingRecord?.diseaseName ?: "") }
                var dose by remember { mutableStateOf(editingRecord?.doseNumber ?: "Mũi 1") }
                var date by remember { mutableStateOf(editingRecord?.dateAdministered ?: "30/12/2026") }
                var facility by remember { mutableStateOf(editingRecord?.facility ?: "VNVC Chơn Thành") }
                var completed by remember { mutableStateOf(editingRecord?.isCompleted ?: true) }
                AlertDialog(
                    onDismissRequest = { showAddRecordDialog = false },
                    title = { Text(if (editingRecord == null) "Thêm mũi tiêm mới" else "Cập nhật mũi tiêm") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = vaccine, onValueChange = { vaccine = it }, label = { Text("Tên vắc-xin") })
                            OutlinedTextField(value = disease, onValueChange = { disease = it }, label = { Text("Bệnh phòng ngừa") })
                            OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Mũi số") })
                            OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Ngày tiêm / Hẹn (dd/MM/yyyy)") })
                            OutlinedTextField(value = facility, onValueChange = { facility = it }, label = { Text("Cơ sở tiêm") })
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = completed, onCheckedChange = { completed = it })
                                Text("Đã tiêm xong (Bỏ tích = Hẹn nhắc)")
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            val nextId = editingRecord?.id ?: ((allRecords.maxOfOrNull { it.id } ?: 0) + 1)
                            val rec = VaccineRecord(
                                id = nextId,
                                childId = selectedChild.id,
                                groupName = "Bổ sung",
                                diseaseName = disease,
                                vaccineName = vaccine,
                                dosage = "0,5 ml",
                                doseNumber = dose,
                                dateAdministered = date,
                                facility = facility,
                                isCompleted = completed,
                                enableAlarm = !completed
                            )
                            val updatedRecords = if (editingRecord == null) {
                                allRecords + rec
                            } else {
                                allRecords.map { if (it.id == editingRecord!!.id) rec else it }
                            }
                            storage.saveRecords(updatedRecords)
                            allRecords = updatedRecords
                            if (!completed) {
                                AlarmScheduler.scheduleReminder(context, rec.id + 100, selectedChild.fullName, vaccine, date)
                            }
                            showAddRecordDialog = false
                        }) { Text("Lưu") }
                    },
                    dismissButton = {
                        if (editingRecord != null) {
                            TextButton(onClick = {
                                val updatedRecords = allRecords.filter { it.id != editingRecord!!.id }
                                storage.saveRecords(updatedRecords)
                                allRecords = updatedRecords
                                showAddRecordDialog = false
                            }) { Text("Xóa", color = Color.Red) }
                        }
                    }
                )
            }
        }
    }
}
