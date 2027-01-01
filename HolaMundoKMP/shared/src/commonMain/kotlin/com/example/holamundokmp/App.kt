package com.example.holamundokmp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.holamundokmp.network.PostScreen

sealed class Screen {
    data object Explore : Screen()
    data object Map : Screen()
    data object MyReports : Screen()
    data object Profile : Screen()
    data object Posts : Screen()
    data class Form(val report: Report? = null) : Screen()
    data class Detail(val report: Report) : Screen()
    data class Confirmation(val isUpdate: Boolean) : Screen()
}

@Composable
fun App() {
    MaterialTheme {
        var reports by remember { mutableStateOf(initialReports) }
        var currentScreen by remember { mutableStateOf<Screen>(Screen.Explore) }
        var showFiltersDialog by remember { mutableStateOf(false) }
        var reportToDelete by remember { mutableStateOf<Report?>(null) }

        // Estados de filtros dinámicos (vacío = Todos/Todas)
        var activeStatuses by remember { mutableStateOf(setOf<ReportStatus>()) }
        var activeCategories by remember { mutableStateOf(setOf<ReportCategory>()) }

        val showBottomBar = currentScreen in listOf(Screen.Explore, Screen.Map, Screen.MyReports, Screen.Profile)

        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                        val navColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GreenPrimary,
                            selectedTextColor = GreenPrimary,
                            indicatorColor = GreenLightBg
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Explore,
                            onClick = { currentScreen = Screen.Explore },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("Explorar") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Map,
                            onClick = { currentScreen = Screen.Map },
                            icon = { Icon(Icons.Default.LocationOn, null) },
                            label = { Text("Mapa") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.MyReports,
                            onClick = { currentScreen = Screen.MyReports },
                            icon = { Icon(Icons.AutoMirrored.Filled.Assignment, null) },
                            label = { Text("Mis reportes") },
                            colors = navColors
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Profile,
                            onClick = { currentScreen = Screen.Profile },
                            icon = { Icon(Icons.Default.Person, null) },
                            label = { Text("Perfil") },
                            colors = navColors
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when (val screen = currentScreen) {
                    Screen.Explore -> ExploreScreen(
                        reports = reports,
                        selectedStatuses = activeStatuses,
                        selectedCategories = activeCategories,
                        onReportClick = { currentScreen = Screen.Detail(it) },
                        onOpenFilters = { showFiltersDialog = true },
                        onCreateClick = { currentScreen = Screen.Form(null) }
                    )
                    Screen.Map -> MapScreen(
                        reports = reports,
                        onReportClick = { currentScreen = Screen.Detail(it) }
                    )
                    Screen.MyReports -> MyReportsScreen(
                        reports = reports,
                        onReportClick = { currentScreen = Screen.Detail(it) }
                    )
                    Screen.Profile -> ProfileScreen(
                        onOpenPosts = { currentScreen = Screen.Posts }
                    )
                    Screen.Posts -> PostScreen(onBack = { currentScreen = Screen.Profile })
                    is Screen.Form -> ReportFormScreen(
                        existingReport = screen.report,
                        onBack = { currentScreen = Screen.Explore },
                        onSave = { cat, desc, loc, hasPhoto ->
                            if (screen.report == null) {
                                val newId = (reports.maxOfOrNull { it.id } ?: 0) + 1
                                val newReport = Report(
                                    id = newId,
                                    category = cat,
                                    description = desc,
                                    location = loc,
                                    distance = "20 m",
                                    timeAgo = "Hace un momento",
                                    status = ReportStatus.RECIBIDO,
                                    usuarioId = CURRENT_USER_ID,
                                    hasPhoto = hasPhoto,
                                    mapXFraction = 0.55f,
                                    mapYFraction = 0.32f
                                )
                                reports = listOf(newReport) + reports
                                currentScreen = Screen.Confirmation(isUpdate = false)
                            } else {
                                reports = reports.map {
                                    if (it.id == screen.report.id) {
                                        it.copy(category = cat, description = desc, location = loc, hasPhoto = hasPhoto)
                                    } else it
                                }
                                currentScreen = Screen.Confirmation(isUpdate = true)
                            }
                        }
                    )
                    is Screen.Detail -> {
                        val freshReport = reports.find { it.id == screen.report.id } ?: screen.report
                        ReportDetailScreen(
                            report = freshReport,
                            onBack = { currentScreen = Screen.Explore },
                            onEdit = { currentScreen = Screen.Form(freshReport) },
                            onDeleteRequest = { reportToDelete = freshReport }
                        )
                    }
                    is Screen.Confirmation -> ConfirmationScreen(
                        isUpdate = screen.isUpdate,
                        onGoMyReports = { currentScreen = Screen.MyReports },
                        onGoExplore = { currentScreen = Screen.Explore }
                    )
                }
            }
        }

        // 5. DIÁLOGO ELIMINAR REPORTE (Delete)
        reportToDelete?.let { report ->
            AlertDialog(
                onDismissRequest = { reportToDelete = null },
                icon = {
                    Box(Modifier.size(52.dp).background(RedSoftBg, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Delete, null, tint = RedDanger, modifier = Modifier.size(28.dp))
                    }
                },
                title = { Text("¿Eliminar reporte?", fontWeight = FontWeight.Bold) },
                text = { Text("Esta acción no se puede deshacer. El reporte se eliminará de tu lista.") },
                confirmButton = {
                    Button(
                        onClick = {
                            reports = reports.filterNot { it.id == report.id }
                            reportToDelete = null
                            currentScreen = Screen.Explore
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Eliminar") }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { reportToDelete = null },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Cancelar", color = Color.Black) }
                }
            )
        }

        // 8. MODAL FILTROS (Lectura avanzada dinámica)
        if (showFiltersDialog) {
            var tempStatuses by remember { mutableStateOf(activeStatuses) }
            var tempCategories by remember { mutableStateOf(activeCategories) }

            AlertDialog(
                onDismissRequest = { showFiltersDialog = false },
                title = { Text("Filtrar reportes", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Estado", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FilterCheckRow("Todos", tempStatuses.isEmpty()) { tempStatuses = emptySet() }
                        ReportStatus.entries.forEach { status ->
                            FilterCheckRow(status.label, status in tempStatuses) {
                                tempStatuses = if (status in tempStatuses) tempStatuses - status else tempStatuses + status
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Categoría", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        FilterCheckRow("Todas", tempCategories.isEmpty()) { tempCategories = emptySet() }
                        ReportCategory.entries.forEach { cat ->
                            FilterCheckRow(cat.label, cat in tempCategories) {
                                tempCategories = if (cat in tempCategories) tempCategories - cat else tempCategories + cat
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            activeStatuses = tempStatuses
                            activeCategories = tempCategories
                            showFiltersDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Aplicar filtros") }
                }
            )
        }
    }
}

@Composable
private fun FilterCheckRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(checkedColor = GreenPrimary)
        )
        Text(label, fontSize = 14.sp)
    }
}