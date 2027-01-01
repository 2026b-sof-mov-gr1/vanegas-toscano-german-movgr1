package com.example.holamundokmp.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.holamundokmp.GrayBg
import com.example.holamundokmp.GreenPrimary
import com.example.holamundokmp.Report
import com.example.holamundokmp.ReportCard
import com.example.holamundokmp.TextSecondary
import com.example.holamundokmp.data.ReportsUiState
import com.example.holamundokmp.data.StorageBanner
import kotlinx.coroutines.launch

// 7. MAPA DE REPORTES (Pines interactivos por categoría)
@Composable
fun MapScreen(state: ReportsUiState, tiles: TileStore, onReportClick: (Report) -> Unit) {
    val reports = state.reports
    val scope = rememberCoroutineScope()
    val mapState = remember { MapState(REFERENCE_LOCATION) }
    var selectedReport by remember(reports) { mutableStateOf(reports.firstOrNull()) }

    Column(Modifier.fillMaxSize().background(GrayBg)) {
        Box(Modifier.fillMaxWidth().background(GreenPrimary).padding(16.dp)) {
            Text("Mapa de reportes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        StorageBanner(state.storage, reports.size)

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val width = maxWidth.value
            val height = maxHeight.value
            // Margen para que ningún pin quede bajo los botones ni cortado por el borde.
            LaunchedEffect(reports) {
                mapState.fit(
                    reports.map { it.point } + REFERENCE_LOCATION,
                    (width - 130).coerceAtLeast(80f),
                    (height - 90).coerceAtLeast(80f)
                )
            }
            TileMap(mapState, tiles, Modifier.fillMaxSize()) {
                Box(
                    Modifier.atLocation(REFERENCE_LOCATION).size(24.dp).background(Color(0x551565C0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(13.dp).background(Color(0xFF1565C0), CircleShape).border(2.dp, Color.White, CircleShape))
                }
                reports.forEach { report ->
                    key(report.id) {
                        ReportPin(
                            report,
                            isSelected = selectedReport?.id == report.id,
                            modifier = Modifier.atLocation(report.point)
                        ) {
                            selectedReport = report
                            scope.launch { mapState.animateTo(report.point) }
                        }
                    }
                }
            }
        }

        // Tarjeta inferior del reporte seleccionado
        Column(Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
            val report = selectedReport
            if (report == null) {
                Text("No hay reportes para mostrar en el mapa.", color = TextSecondary, fontSize = 14.sp)
            } else {
                Text("${report.location} · a ${report.distance}", fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                Spacer(Modifier.height(8.dp))
                ReportCard(report = report, onClick = { onReportClick(report) })
            }
        }
    }
}

@Composable
private fun ReportPin(report: Report, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .zIndex(if (isSelected) 1f else 0f)
            .size(if (isSelected) 48.dp else 38.dp)
            .shadow(4.dp, CircleShape)
            .background(report.category.pinColor, CircleShape)
            .border(if (isSelected) 3.dp else 2.dp, Color.White, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(report.category.icon, contentDescription = report.category.label, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/** Selector del formulario: el punto elegido es el que queda bajo el marcador central. */
@Composable
fun LocationPicker(state: MapState, tiles: TileStore, modifier: Modifier = Modifier) {
    TileMap(state, tiles, modifier.clip(RoundedCornerShape(12.dp))) {
        // El icono se sube media altura para que la punta señale el centro.
        Icon(
            Icons.Default.LocationOn,
            contentDescription = "Punto del reporte",
            tint = GreenPrimary,
            modifier = Modifier.align(Alignment.Center).offset(y = (-20).dp).size(44.dp)
        )
    }
}
