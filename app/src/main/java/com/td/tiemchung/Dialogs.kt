package com.td.tiemchung

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.td.tiemchung.data.*

@Composable
fun EditChildDialog(
    child: ChildProfile,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (ChildProfile) -> Unit,
    onDelete: () -> Unit
) {
    var name by remember { mutableStateOf(child.fullName) }
    var dob by remember { mutableStateOf(child.dob) }
    var gender by remember { mutableStateOf(child.gender) }
    var nationalId by remember { mutableStateOf(child.nationalImmunizationId) }
    var address by remember { mutableStateOf(child.address) }

    AlertDialog(
        onDismissRequest = onDismiss,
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
        confirmButton = {
            Button(onClick = { onSave(child.copy(fullName = name, dob = dob, gender = gender, nationalImmunizationId = nationalId, address = address)) }) { Text("Lưu") }
        },
        dismissButton = {
            if (canDelete) TextButton(onClick = onDelete) { Text("Xóa hồ sơ", color = Color.Red) }
        }
    )
}

@Composable
fun EditVaccineDialog(
    childId: Int,
    record: VaccineRecord?,
    nextId: Int,
    onDismiss: () -> Unit,
    onSave: (VaccineRecord) -> Unit,
    onDelete: () -> Unit
) {
    var vaccine by remember { mutableStateOf(record?.vaccineName ?: "") }
    var disease by remember { mutableStateOf(record?.diseaseName ?: "") }
    var dose by remember { mutableStateOf(record?.doseNumber ?: "Mũi 1") }
    var date by remember { mutableStateOf(record?.dateAdministered ?: "30/12/2026") }
    var facility by remember { mutableStateOf(record?.facility ?: "VNVC Chơn Thành") }
    var completed by remember { mutableStateOf(record?.isCompleted ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thông tin mũi tiêm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = vaccine, onValueChange = { vaccine = it }, label = { Text("Tên vắc-xin") })
                OutlinedTextField(value = disease, onValueChange = { disease = it }, label = { Text("Bệnh phòng ngừa") })
                OutlinedTextField(value = dose, onValueChange = { dose = it }, label = { Text("Mũi số") })
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Ngày (dd/MM/yyyy)") })
                OutlinedTextField(value = facility, onValueChange = { facility = it }, label = { Text("Cơ sở tiêm") })
                Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = completed, onCheckedChange = { completed = it }); Text("Đã tiêm xong") }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(VaccineRecord(record?.id ?: nextId, childId, "Bổ sung", disease, vaccine, "0,5 ml", dose, date, facility, completed, !completed))
            }) { Text("Lưu") }
        },
        dismissButton = {
            if (record != null) TextButton(onClick = onDelete) { Text("Xóa", color = Color.Red) }
        }
    )
}
