package com.td.tiemchung

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.td.tiemchung.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditChildDialog(child: ChildProfile, canDelete: Boolean, onDismiss: () -> Unit, onSave: (ChildProfile) -> Unit, onDelete: () -> Unit) {
    var name by remember { mutableStateOf(child.fullName) }
    var dob by remember { mutableStateOf(child.dob) }
    var gender by remember { mutableStateOf(child.gender) }
    var nationalId by remember { mutableStateOf(child.nationalImmunizationId) }
    var address by remember { mutableStateOf(child.address) }
    var weight by remember { mutableStateOf(child.weight) }
    var height by remember { mutableStateOf(child.height) }

    AlertDialog(
        onDismissRequest = onDismiss, title = { Text("Sửa hồ sơ & Chỉ số bé") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") })
                OutlinedTextField(value = dob, onValueChange = { dob = it }, label = { Text("Ngày sinh") })
                OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Giới tính") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Cân nặng") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = height, onValueChange = { height = it }, label = { Text("Chiều cao") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = nationalId, onValueChange = { nationalId = it }, label = { Text("Mã TCQG") })
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") })
            }
        },
        confirmButton = { Button(onClick = { onSave(child.copy(fullName = name, dob = dob, gender = gender, nationalImmunizationId = nationalId, address = address, weight = weight, height = height)) }) { Text("Lưu") } },
        dismissButton = { if (canDelete) TextButton(onClick = onDelete) { Text("Xóa hồ sơ", color = Color.Red) } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVaccineDialog(childId: Int, record: VaccineRecord?, defaultCompleted: Boolean, nextId: Int, onDismiss: () -> Unit, onSave: (VaccineRecord) -> Unit, onDelete: () -> Unit) {
    var vaccine by remember { mutableStateOf(record?.vaccineName ?: "") }
    var disease by remember { mutableStateOf(record?.diseaseName ?: "") }
    var dose by remember { mutableStateOf(record?.doseNumber ?: if (defaultCompleted) "Mũi 1" else "Mũi nhắc") }
    var date by remember { mutableStateOf(record?.dateAdministered ?: if (defaultCompleted) "31/12/2026" else "01/08/2027") }
    var facility by remember { mutableStateOf(record?.facility ?: "VNVC Chơn Thành") }
    var costText by remember { mutableStateOf(if ((record?.cost ?: 0L) > 0L) record?.cost.toString() else "") }
    var note by remember { mutableStateOf(record?.note ?: "") }
    var completed by remember { mutableStateOf(record?.isCompleted ?: defaultCompleted) }

    AlertDialog(
        onDismissRequest = onDismiss, title = { Text(if (completed) "Ghi nhận mũi đã tiêm" else "Đặt lịch mũi tiêm nhắc") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = completed, onClick = { completed = true }, label = { Text("Đã tiêm") })
                    FilterChip(selected = !completed, onClick = { completed = false }, label = { Text("Hẹn tiêm nhắc") })
                }
                OutlinedTextField(value = vaccine, onValueChange = { vaccine = it }, label = { Text("Tên vắc-xin") }, singleLine = true)
                OutlinedTextField(value = disease, onValueChange = { disease = it }, label = { Text("Bệnh phòng ngừa") }, singleLine = true)
                OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Mũi số / Mũi nhắc") }, singleLine = true)
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Ngày (dd/MM/yyyy)") }, singleLine = true)
                OutlinedTextField(value = facility, onValueChange = { facility = it }, label = { Text("Cơ sở tiêm chủng") }, singleLine = true)
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Chi phí mũi tiêm (VNĐ)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Ghi chú phản ứng sau tiêm") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(colors = ButtonDefaults.buttonColors(containerColor = if (completed) Color(0xFFD81B60) else Color(0xFFE65100)),
                onClick = {
                    val parsedCost = costText.toLongOrNull() ?: 0L
                    onSave(VaccineRecord(record?.id ?: nextId, childId, if (completed) "Đã tiêm" else "Lịch nhắc", disease, vaccine, "0,5 ml", dose, date, facility, completed, !completed, note, parsedCost))
                }
            ) { Text(if (completed) "Lưu mũi tiêm" else "Lưu & Đặt chuông") }
        },
        dismissButton = { if (record != null) TextButton(onClick = onDelete) { Text("Xóa", color = Color.Red) } }
    )
}
