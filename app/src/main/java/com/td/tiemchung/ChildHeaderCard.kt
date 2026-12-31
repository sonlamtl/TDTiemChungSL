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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.td.tiemchung.data.ChildProfile

@Composable
fun ChildSelectorRow(children: List<ChildProfile>, selectedId: Int?, onSelect: (Int) -> Unit, onAdd: () -> Unit, onDelete: (ChildProfile) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        items(children) { c ->
            FilterChip(
                selected = c.id == selectedId, onClick = { onSelect(c.id) }, shape = RoundedCornerShape(20.dp),
                label = { Text(c.fullName, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingIcon = if (children.size > 1 && c.id != children.first().id) {
                    { Icon(Icons.Default.Close, "Xóa", Modifier.size(15.dp).clickable { onDelete(c) }, tint = Color(0xFFD81B60)) }
                } else null
            )
        }
        item {
            AssistChip(
                onClick = onAdd, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Color(0xFFD81B60)),
                leadingIcon = { Icon(Icons.Default.PersonAdd, null, Modifier.size(15.dp), tint = Color(0xFFD81B60)) },
                label = { Text("Thêm bé", fontSize = 12.sp, maxLines = 1, color = Color(0xFFD81B60)) }
            )
        }
    }
}

@Composable
fun ChildInfoCard(
    child: ChildProfile,
    onPickAvatar: () -> Unit,
    onEdit: () -> Unit,
    latestWeight: String? = null,
    latestHeight: String? = null
) {
    val displayWeight = latestWeight?.takeIf { it.isNotBlank() && it != "-" } ?: child.weight
    val displayHeight = latestHeight?.takeIf { it.isNotBlank() && it != "-" } ?: child.height

    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC)), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White).border(2.dp, Color(0xFFD81B60), CircleShape).clickable { onPickAvatar() }, contentAlignment = Alignment.Center) {
                if (child.avatarUri != null) AsyncImage(model = child.avatarUri, contentDescription = "Avatar", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                else Icon(Icons.Default.AddAPhoto, "Ảnh", Modifier.size(22.dp), tint = Color(0xFFD81B60))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(child.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color(0xFFD81B60))
                Text("Ngày sinh: ${child.dob} | Giới tính: ${child.gender}", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Cân nặng: $displayWeight | Cao: $displayHeight", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium)
                Text("Mã TCQG: ${child.nationalImmunizationId}", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Địa chỉ: ${child.address}", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.Edit, "Sửa", Modifier.size(18.dp), tint = Color(0xFFD81B60)) }
        }
    }
}
