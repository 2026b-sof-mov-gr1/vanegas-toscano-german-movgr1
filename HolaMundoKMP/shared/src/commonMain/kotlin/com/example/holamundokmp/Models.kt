package com.example.holamundokmp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
    val distance: String,
    /** Fecha de creación en milisegundos desde 1970. */
    val createdAt: Long,
    val status: ReportStatus,
    val usuarioId: String,
    val hasPhoto: Boolean = true,
    val mapXFraction: Float = 0.5f,
    val mapYFraction: Float = 0.5f
) {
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
        distance = "150 m",
        createdAt = hoursAgo(1),
        status = ReportStatus.RECIBIDO,
        usuarioId = CURRENT_USER_ID,
        mapXFraction = 0.35f,
        mapYFraction = 0.48f
    ),
    Report(
        id = "",
        category = ReportCategory.LUMINARIA,
        description = "Poste de luz apagado desde hace tres noches en la esquina.",
        location = "Calle Pichincha",
        distance = "320 m",
        createdAt = hoursAgo(3),
        status = ReportStatus.EN_PROCESO,
        usuarioId = CURRENT_USER_ID,
        mapXFraction = 0.72f,
        mapYFraction = 0.42f
    ),
    Report(
        id = "",
        category = ReportCategory.FUGA_AGUA,
        description = "Tubería rota con desperdicio constante de agua potable.",
        location = "Av. 10 de Agosto",
        distance = "540 m",
        createdAt = hoursAgo(6),
        status = ReportStatus.RECIBIDO,
        usuarioId = "user-2",
        mapXFraction = 0.42f,
        mapYFraction = 0.72f
    ),
    Report(
        id = "",
        category = ReportCategory.BASURA,
        description = "Contenedor desbordado y acumulación de desechos en la acera.",
        location = "Parque Central",
        distance = "800 m",
        createdAt = hoursAgo(24),
        status = ReportStatus.RESUELTO,
        usuarioId = CURRENT_USER_ID,
        mapXFraction = 0.25f,
        mapYFraction = 0.26f
    )
)

/** Datos de ejemplo de la base NoSQL, distintos para que el cambio de origen sea evidente. */
fun sampleNoSqlReports() = listOf(
    Report(
        id = "",
        category = ReportCategory.BASURA,
        description = "Fundas de basura acumuladas junto a la parada de bus.",
        location = "Av. Patria y Av. 12 de Octubre",
        distance = "210 m",
        createdAt = hoursAgo(2),
        status = ReportStatus.EN_PROCESO,
        usuarioId = CURRENT_USER_ID,
        mapXFraction = 0.62f,
        mapYFraction = 0.25f
    ),
    Report(
        id = "",
        category = ReportCategory.LUMINARIA,
        description = "Luminaria parpadeante frente a la entrada de la universidad.",
        location = "Calle Ladrón de Guevara",
        distance = "450 m",
        createdAt = hoursAgo(8),
        status = ReportStatus.RECIBIDO,
        usuarioId = CURRENT_USER_ID,
        mapXFraction = 0.28f,
        mapYFraction = 0.58f
    )
)
