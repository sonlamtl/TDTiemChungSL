package com.td.tiemchung

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.td.tiemchung.data.*
import com.td.tiemchung.utils.*

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            var children by remember { mutableStateOf(AppStorage.loadChildren(context)) }
            var selectedId by remember { mutableStateOf(children.firstOrNull()?.id ?: 1) }
            var allRecords by remember { mutableStateOf(AppStorage.loadRecords(context)) }
            var showEditChildDialog by remember { mutableStateOf(false) }
            var editingRecord by remember { mutableStateOf<VaccineRecord?>(null) }
            var showAddRecordDialog by remember { mutableStateOf(false) }

            val selectedChild = children.find { it.id == selectedId } ?: children.firstOrNull()
            val childRecords = allRecords.filter { it.childId == selectedChild?.id }

            val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
                if (uri != null && selectedChild != null) {
                    try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
                    val updated = children.map { if (it.id == selectedChild.id) it.copy(avatarUri = uri.toString()) else it }.toMutableList()
                    children = updated; AppStorage.saveChildren(context, updated)
                }
            }

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("TD Tiêm Chủng SL", fontWeight = FontWeight.Bold, color = Color.White) },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFD81B60)),
                        actions = {
                            IconButton(onClick = { selectedChild?.let { PdfExporter.exportAndPreviewPdf(context, it, childRecords) } }) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.White)
                            }
                        }
                    )
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = { editingRecord = null; showAddRecordDialog = true },
                        containerColor = Color(0xFFD81B60), contentColor = Color.White,
                        icon = { Icon(Icons.Default.Add, null) }, text = { Text("Thêm mũi tiêm") }
                    )
                }
            ) { pad ->
                LazyColumn(modifier = Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            items(children) { c ->
                                FilterChip(
                                    selected = c.id == selectedChild?.id, onClick = { selectedId = c.id },
                                    shape = RoundedCornerShape(20.dp), label = { Text(c.fullName, fontSize = 13.sp, maxLines = 1) }
                                )
                            }
                            item {
                                AssistChip(
                                    onClick = {
                                        val nextId = (children.maxOfOrNull { it.id } ?: 1) + 1
                                        val newChild = ChildProfile(nextId, "BÉ THỨ $nextId", "01/01/2026", "Nữ", "NEW-00$nextId", "", "Chơn Thành, Đồng Nai", "0866.493.193")
                                        val updated = (children + newChild).toMutableList()
                                        children = updated; selectedId = nextId; AppStorage.saveChildren(context, updated)
                                    },
                                    shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFFD81B60)),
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
                                    Box(
                                        modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White).border(2.dp, Color(0xFFD81B60), CircleShape).clickable { avatarPicker.launch(arrayOf("image/*")) },
                                        contentAlignment = Alignment.Center
                                    ) {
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
                                    IconButton(onClick = { showEditChildDialog = true }) { Icon(Icons.Default.Edit, "Sửa", tint = Color(0xFFD81B60)) }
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
                                Icon(if (r.isCompleted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive, null, tint = if (r.isCompleted) Color(0xFF2E7D32) else Color(0xFFE65100))
                            }
                        }
                    }
                }
            }

            if (showEditChildDialog && selectedChild != null) {
                var name by remember { mutableStateOf(selectedChild.fullName) }
                var dob by remember { mutableStateOf(selectedChild.dob) }
                var gender by remember { mutableStateOf(selectedChild.gender) }
                var nationalId by remember { mutableStateOf(selectedChild.nationalImmunizationId) }
                var address by remember { mutableStateOf(selectedChild.address) }
                AlertDialog(
                    onDismissRequest = { showEditChildDialog = false },
                    title = { Text("Sửa thông tin bé") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") })
                            OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Ngày sinh") })
                            OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Giới tính") })
                            OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("Mã TCQG") })
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") })
                        }
                    },
