package com.example.holamundokmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GreenPrimary = Color(0xFF0B7A3E)
val GreenDark = Color(0xFF075E2F)
val GreenLightBg = Color(0xFFE6F4EA)
val RedDanger = Color(0xFFD32F2F)
val RedSoftBg = Color(0xFFFFEBEE)
val GrayBg = Color(0xFFF4F6F8)
val GrayBorder = Color(0xFFE0E4E8)
val TextSecondary = Color(0xFF5F6B7A)

/** Barra superior verde con botón de volver. */
@Composable
fun BackHeader(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(GreenPrimary).padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
        }
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StatusBadge(status: ReportStatus) {
    Row(
        modifier = Modifier
            .background(status.bgColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (status == ReportStatus.RESUELTO) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = status.textColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = status.label,
            color = status.textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun ReportPhotoPlaceholder(
    category: ReportCategory,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    iconSize: Dp = 32.dp
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(category.softBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = category.label,
            tint = category.pinColor,
            modifier = Modifier.size(iconSize)
        )
    }
}