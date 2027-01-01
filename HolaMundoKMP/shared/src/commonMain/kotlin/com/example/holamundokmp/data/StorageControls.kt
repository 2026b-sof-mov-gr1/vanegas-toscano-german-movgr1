package com.example.holamundokmp.data

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val StorageType.color
    get() = when (this) {
        StorageType.SQL -> Color(0xFF1565C0)
        StorageType.NOSQL -> Color(0xFF6A1B9A)
    }

/** Interruptor SQL / NoSQL para la barra superior. */
@Composable
fun StorageSwitch(storage: StorageType, onChange: (StorageType) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        StorageSwitchLabel(StorageType.SQL, storage)
        Switch(
            checked = storage == StorageType.NOSQL,
            onCheckedChange = { onChange(if (it) StorageType.NOSQL else StorageType.SQL) },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = StorageType.NOSQL.color,
                checkedBorderColor = Color.White,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = StorageType.SQL.color,
                uncheckedBorderColor = Color.White
            ),
            modifier = Modifier.semantics { contentDescription = "Usar base de datos NoSQL" }
        )
        StorageSwitchLabel(StorageType.NOSQL, storage)
    }
}

@Composable
private fun StorageSwitchLabel(type: StorageType, selected: StorageType) {
    Text(
        type.label,
        color = Color.White,
        fontSize = 13.sp,
        fontWeight = if (type == selected) FontWeight.Bold else FontWeight.Normal
    )
}

/** Franja de color que indica de qué base de datos proviene la lista. */
@Composable
fun StorageBanner(storage: StorageType, count: Int) {
    Row(
        Modifier.fillMaxWidth().background(storage.color).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            if (storage == StorageType.SQL) Icons.Default.TableRows else Icons.Default.DataObject,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Text(
            "Datos de ${storage.label} · ${storage.engine}",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Box(Modifier.background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp)) {
            Text("$count", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}
