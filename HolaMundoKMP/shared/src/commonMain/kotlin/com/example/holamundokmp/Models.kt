package com.example.holamundokmp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.holamundokmp.map.GeoPoint
import com.example.holamundokmp.map.REFERENCE_LOCATION
import com.example.holamundokmp.map.distanceTo
import com.example.holamundokmp.map.formatDistance
import kotlin.time.Clock

const val CURRENT_USER_ID = "user-1"

enum class ReportCategory(
    val label: String,
    val icon: ImageVector,
    val pinColor: Color,
    val softBg: Color
) {
    BACHE("Bache", Icons.Default.Warning, Color(0xFF1565C0), Color(0xFFE3F2FD)),
    LUMINARIA("Luminaria", Icons.Default.Lightbulb, Color(0xFFEF6C00), Color(0xFFFFF3E0)),
    FUGA_AGUA("Fuga de agua", Icons.Default.WaterDrop, Color(0xFFD32F2F), Color(0xFFFFEBEE)),
    BASURA("Basura", Icons.Default.Delete, Color(0xFF2E7D32), Color(0xFFE8F5E9))
}

enum class ReportStatus(
    val label: String,
    val bgColor: Color,
    val textColor: Color
) {
    RECIBIDO("Recibido", Color(0xFFDCEEFF), Color(0xFF1565C0)),
    EN_PROCESO("En proceso", Color(0xFFFFF0D4), Color(0xFFD87A00)),
    RESUELTO("Resuelto", Color(0xFFD8F5E1), Color(0xFF1B7A3E))
}

data class Report(
    /** Lo asigna cada motor: número autoincremental en SQL, UUID del documento en NoSQL. */
    val id: String,
    val category: ReportCategory,
    val description: String,
    val location: String,
    /** Fecha de creación en milisegundos desde 1970. */
    val createdAt: Long,
    val status: ReportStatus,
    val usuarioId: String,
    val hasPhoto: Boolean = true,
    val point: GeoPoint = REFERENCE_LOCATION
) {
    val distanceMeters: Double get() = REFERENCE_LOCATION.distanceTo(point)
    val distance: String get() = formatDistance(distanceMeters)
    val timeAgo: String get() = relativeTime(createdAt)
}

fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

fun relativeTime(createdAt: Long, now: Long = nowMillis()): String {
    val minutes = (now - createdAt) / 60_000
    val hours = minutes / 60
    val days = hours / 24
    return when {
        minutes < 1 -> "Hace un momento"
        minutes < 60 -> "Hace $minutes min"
        hours == 1L -> "Hace 1 hora"
        hours < 24 -> "Hace $hours horas"
        days == 1L -> "Hace 1 día"
        else -> "Hace $days días"
    }
}

private fun hoursAgo(hours: Int): Long = nowMillis() - hours * 3_600_000L

/** Datos de ejemplo de la base SQL (los del taller anterior). */
fun sampleSqlReports() = listOf(
    Report(
        id = "",
        category = ReportCategory.BACHE,
        description = "Hay un bache grande que dificulta el paso de los vehículos.",
        location = "Av. América y Calle Río Verde",
        createdAt = hoursAgo(1),
        status = ReportStatus.RECIBIDO,
        usuarioId = CURRENT_USER_ID,
        point = GeoPoint(-0.1989415, -78.5005512)
    ),
    Report(
        id = "",
        category = ReportCategory.LUMINARIA,
        description = "Poste de luz apagado desde hace tres noches en la esquina.",
        location = "Calle Pichincha",
        createdAt = hoursAgo(3),
        status = ReportStatus.EN_PROCESO,
        usuarioId = CURRENT_USER_ID,
        point = GeoPoint(-0.2199568, -78.5073760)
    ),
    Report(
        id = "",
        category = ReportCategory.FUGA_AGUA,
        description = "Tubería rota con desperdicio constante de agua potable.",
        location = "Av. 10 de Agosto",
        createdAt = hoursAgo(6),
        status = ReportStatus.RECIBIDO,
        usuarioId = "user-2",
        point = GeoPoint(-0.2142484, -78.5031285)
    ),
    Report(
        id = "",
        category = ReportCategory.BASURA,
        description = "Contenedor desbordado y acumulación de desechos en la acera.",
        location = "Parque Central",
        createdAt = hoursAgo(24),
        status = ReportStatus.RESUELTO,
        usuarioId = CURRENT_USER_ID,
        point = GeoPoint(-0.2088646, -78.4980371)
    )
)

/** Datos de ejemplo de la base NoSQL, distintos para que el cambio de origen sea evidente. */
fun sampleNoSqlReports() = listOf(
    Report(
        id = "",
        category = ReportCategory.BASURA,
        description = "Fundas de basura acumuladas junto a la parada de bus.",
        location = "Av. Patria y Av. 12 de Octubre",
        createdAt = hoursAgo(2),
        status = ReportStatus.EN_PROCESO,
        usuarioId = CURRENT_USER_ID,
        point = GeoPoint(-0.2102333, -78.4936646)
    ),
    Report(
        id = "",
        category = ReportCategory.LUMINARIA,
        description = "Luminaria parpadeante frente a la entrada de la universidad.",
        location = "Calle Ladrón de Guevara",
        createdAt = hoursAgo(8),
        status = ReportStatus.RECIBIDO,
        usuarioId = CURRENT_USER_ID,
        point = GeoPoint(-0.2127082, -78.4891386)
    )
)

/**
 * Coordenada de un reporte guardado cuando el mapa era un dibujo y la posición era una fracción de la pantalla.
 * Los ejemplos reciben su lugar real; los demás, uno proporcional alrededor del punto de referencia.
 */
fun legacyPoint(description: String, x: Float, y: Float): GeoPoint =
    (sampleSqlReports() + sampleNoSqlReports()).find { it.description == description }?.point
        ?: GeoPoint(
            REFERENCE_LOCATION.latitude + (0.5 - y) * 0.02,
            REFERENCE_LOCATION.longitude + (x - 0.5) * 0.02
        )
