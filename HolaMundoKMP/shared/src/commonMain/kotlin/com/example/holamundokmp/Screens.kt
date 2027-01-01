package com.example.holamundokmp

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.holamundokmp.data.ReportsUiState
import com.example.holamundokmp.data.StorageBanner
import com.example.holamundokmp.data.StorageSwitch
import com.example.holamundokmp.data.StorageType

// 1. EXPLORAR (Listar - Read)
@Composable
fun ExploreScreen(
    state: ReportsUiState,
    onStorageChange: (StorageType) -> Unit,
    selectedStatuses: Set<ReportStatus>,
    selectedCategories: Set<ReportCategory>,
    onReportClick: (Report) -> Unit,
    onOpenFilters: () -> Unit,
    onCreateClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("Todos") }

    val filtered = state.reports.filter { report ->
        val matchesSearch = searchQuery.isBlank() ||
                report.category.label.contains(searchQuery, ignoreCase = true) ||
                report.location.contains(searchQuery, ignoreCase = true) ||
                report.description.contains(searchQuery, ignoreCase = true)

        val matchesChip = when (selectedChip) {
            "Resueltos" -> report.status == ReportStatus.RESUELTO
            "Cerca de mí" -> report.distance.filter { it.isDigit() }.toIntOrNull()?.let { it <= 400 } ?: true
            else -> true
        }

        val matchesStatus = selectedStatuses.isEmpty() || report.status in selectedStatuses
        val matchesCategory = selectedCategories.isEmpty() || report.category in selectedCategories

        matchesSearch && matchesChip && matchesStatus && matchesCategory
    }

    Box(Modifier.fillMaxSize().background(GrayBg)) {
        Column(Modifier.fillMaxSize()) {
            // Cabecera verde
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GreenPrimary)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mi barrio", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    StorageSwitch(state.storage, onStorageChange)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Reporta y mejora\ntu barrio",
                    color = Color.White,
                    fontSize = 23.sp,
                    lineHeight = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar reportes...", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                    trailingIcon = {
                        IconButton(onClick = onOpenFilters) {
                            Icon(Icons.Default.Tune, contentDescription = "Filtros", tint = GreenPrimary)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            StorageBanner(state.storage, state.reports.size)

            // Chips rápidos
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Cerca de mí", "Resueltos").forEach { chip ->
                    val isSelected = selectedChip == chip
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedChip = chip },
                        label = { Text(chip, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        )
                    )
                }
            }

            if (state.isLoading) {
                LoadingReports()
            } else if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No se encontraron reportes con esos filtros.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { report ->
                        ReportCard(report = report, onClick = { onReportClick(report) })
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateClick,
            containerColor = GreenPrimary,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo reporte", modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun LoadingReports() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = GreenPrimary)
    }
}

@Composable
fun ReportCard(report: Report, showLocation: Boolean = false, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ReportPhotoPlaceholder(
                category = report.category,
                modifier = Modifier.size(76.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        report.category.icon,
                        contentDescription = null,
                        tint = report.category.pinColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(report.category.label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (showLocation) report.location else report.distance,
                        color = TextSecondary,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(report.timeAgo, color = TextSecondary, fontSize = 12.sp)
                }
                Spacer(Modifier.height(6.dp))
                StatusBadge(report.status)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary)
        }
    }
}

// 2 y 4. CREAR / EDITAR REPORTE (Create / Update con validaciones)
@Composable
fun ReportFormScreen(
    existingReport: Report?,
    onBack: () -> Unit,
    onSave: (ReportCategory, String, String, Boolean) -> Unit
) {
    var category by remember { mutableStateOf(existingReport?.category) }
    var hasPhoto by remember { mutableStateOf(existingReport?.hasPhoto ?: false) }
    var description by remember { mutableStateOf(existingReport?.description ?: "") }
    var location by remember { mutableStateOf(existingReport?.location ?: "Av. América y Calle Río Verde") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().background(GreenPrimary).padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
            Text(
                if (existingReport == null) "Nuevo reporte" else "Editar reporte",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Categoría *", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))

            val categories = ReportCategory.entries
            for (row in 0..1) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0..1) {
                        val item = categories[row * 2 + col]
                        val selected = category == item
                        OutlinedCard(
                            onClick = {
                                category = item
                                errorMessage = null
                            },
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = if (selected) GreenLightBg else Color.White
                            ),
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GreenPrimary else GrayBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                        ) {
                            Column(
                                Modifier.padding(vertical = 14.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(item.icon, null, tint = if (selected) GreenPrimary else TextSecondary)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    item.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) GreenDark else Color.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Fotografía *", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (hasPhoto) {
                    Box(Modifier.size(96.dp)) {
                        ReportPhotoPlaceholder(
                            category = category ?: ReportCategory.BACHE,
                            modifier = Modifier.fillMaxSize()
                        )
                        IconButton(
                            onClick = { hasPhoto = false },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Quitar foto", tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                OutlinedCard(
                    onClick = {
                        hasPhoto = true
                        errorMessage = null
                    },
                    border = BorderStroke(1.5.dp, GreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(96.dp)
                ) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = GreenPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text("Agregar\nfoto", color = GreenPrimary, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Descripción *", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = description,
                onValueChange = {
                    if (it.length <= 200) {
                        description = it
                        errorMessage = null
                    }
                },
                placeholder = { Text("Describe el problema de forma clara...") },
                modifier = Modifier.fillMaxWidth().height(115.dp),
                shape = RoundedCornerShape(12.dp),
                supportingText = { Text("${description.length}/200", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) }
            )

            Spacer(Modifier.height(10.dp))
            Text("Ubicación *", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = location,
                onValueChange = {
                    location = it
                    errorMessage = null
                },
                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = GreenPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(10.dp))
                Text(errorMessage!!, color = RedDanger, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(22.dp))
            Button(
                onClick = {
                    when {
                        category == null -> errorMessage = "Debes seleccionar una categoría."
                        !hasPhoto -> errorMessage = "Debes agregar una fotografía del problema."
                        description.isBlank() -> errorMessage = "La descripción es obligatoria."
                        location.isBlank() -> errorMessage = "La ubicación es obligatoria."
                        else -> onSave(category!!, description.trim(), location.trim(), hasPhoto)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(
                    if (existingReport == null) "Crear reporte" else "Guardar cambios",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// 3. DETALLE DEL REPORTE (Opciones CRUD restringidas al autor)
@Composable
fun ReportDetailScreen(
    report: Report,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val isOwner = report.usuarioId == CURRENT_USER_ID

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().background(GreenPrimary).padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
            }
            Text("Detalle del reporte", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }

        Column(Modifier.weight(1f).padding(16.dp).verticalScroll(rememberScrollState())) {
            ReportPhotoPlaceholder(
                category = report.category,
                modifier = Modifier.fillMaxWidth().height(190.dp),
                cornerRadius = 14.dp,
                iconSize = 56.dp
            )

            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(report.category.icon, null, tint = report.category.pinColor)
                    Spacer(Modifier.width(8.dp))
                    Text(report.category.label, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                StatusBadge(report.status)
            }

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("${report.location} (${report.distance})", color = TextSecondary, fontSize = 14.sp)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Schedule, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(report.timeAgo, color = TextSecondary, fontSize = 13.sp)
            }

            HorizontalDivider(Modifier.padding(vertical = 14.dp), color = GrayBorder)
            Text("Descripción", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(6.dp))
            Text(report.description, color = Color.DarkGray, fontSize = 14.sp, lineHeight = 20.sp)

            HorizontalDivider(Modifier.padding(vertical = 14.dp), color = GrayBorder)
            Text("Seguimiento", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))

            TimelineStep("Reporte recibido", "Registrado en el sistema", completed = true)
            TimelineStep(
                "En proceso",
                "Personal municipal asignado",
                completed = report.status == ReportStatus.EN_PROCESO || report.status == ReportStatus.RESUELTO
            )
            TimelineStep(
                "Resuelto",
                "Problema solucionado",
                completed = report.status == ReportStatus.RESUELTO,
                isLast = true
            )
        }

        if (isOwner) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    border = BorderStroke(1.dp, GreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(Icons.Default.Edit, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Editar", color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onDeleteRequest,
                    border = BorderStroke(1.dp, RedDanger),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(Icons.Default.Delete, null, tint = RedDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Eliminar", color = RedDanger, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TimelineStep(title: String, subtitle: String, completed: Boolean, isLast: Boolean = false) {
    Row(Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (completed) GreenPrimary else Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
            if (!isLast) {
                Box(Modifier.width(2.dp).height(26.dp).background(if (completed) GreenPrimary else GrayBorder))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.padding(bottom = 12.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (completed) Color.Black else TextSecondary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
    }
}

// 6. MIS REPORTES (Con pestañas Mis reportes e Historial)
@Composable
fun MyReportsScreen(
    state: ReportsUiState,
    onStorageChange: (StorageType) -> Unit,
    onReportClick: (Report) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Mis reportes, 1 = Historial
    val myReports = state.reports.filter { it.usuarioId == CURRENT_USER_ID }
    val displayed = if (selectedTab == 0) {
        myReports.filter { it.status != ReportStatus.RESUELTO }
    } else {
        myReports.filter { it.status == ReportStatus.RESUELTO }
    }

    Column(Modifier.fillMaxSize().background(GrayBg)) {
        Row(
            Modifier.fillMaxWidth().background(GreenPrimary).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mis reportes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            StorageSwitch(state.storage, onStorageChange)
        }
        StorageBanner(state.storage, myReports.size)

        // Pestañas tipo píldora
        Row(
            Modifier.fillMaxWidth().padding(14.dp).clip(RoundedCornerShape(24.dp)).background(Color(0xFFE5E9EC)).padding(4.dp)
        ) {
            listOf("Mis reportes", "Historial").forEachIndexed { index, label ->
                val active = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) GreenPrimary else Color.Transparent)
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (active) Color.White else TextSecondary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }

        if (state.isLoading) {
            LoadingReports()
        } else if (displayed.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (selectedTab == 0) "No tienes reportes activos." else "No tienes reportes resueltos en el historial.",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayed, key = { it.id }) { report ->
                    ReportCard(report = report, showLocation = true, onClick = { onReportClick(report) })
                }
            }
        }
    }
}

// 7. MAPA DE REPORTES (Pines interactivos por categoría)
@Composable
fun MapScreen(state: ReportsUiState, onReportClick: (Report) -> Unit) {
    val reports = state.reports
    var selectedReport by remember(reports) { mutableStateOf(reports.firstOrNull()) }

    Column(Modifier.fillMaxSize().background(GrayBg)) {
        Box(Modifier.fillMaxWidth().background(GreenPrimary).padding(16.dp)) {
            Text("Mapa de reportes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        StorageBanner(state.storage, reports.size)

        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().background(Color(0xFFE6ECEF))
        ) {
            val mapW = maxWidth
            val mapH = maxHeight

            // Calles simuladas para contexto visual
            Box(Modifier.fillMaxWidth().height(12.dp).offset(y = mapH * 0.35f).background(Color.White))
            Box(Modifier.fillMaxWidth().height(10.dp).offset(y = mapH * 0.68f).background(Color.White))
            Box(Modifier.fillMaxHeight().width(12.dp).offset(x = mapW * 0.48f).background(Color.White))

            // Punto azul de ubicación del usuario
            Box(
                Modifier
                    .offset(x = mapW * 0.48f - 12.dp, y = mapH * 0.52f - 12.dp)
                    .size(24.dp)
                    .background(Color(0x331565C0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(12.dp).background(Color(0xFF1565C0), CircleShape).border(2.dp, Color.White, CircleShape))
            }

            // Pines interactivos de reportes
            reports.forEach { report ->
                val isSelected = selectedReport?.id == report.id
                Box(
                    modifier = Modifier
                        .offset(x = mapW * report.mapXFraction - 20.dp, y = mapH * report.mapYFraction - 20.dp)
                        .size(if (isSelected) 46.dp else 38.dp)
                        .shadow(4.dp, CircleShape)
                        .background(report.category.pinColor, CircleShape)
                        .border(if (isSelected) 3.dp else 2.dp, Color.White, CircleShape)
                        .clickable { selectedReport = report },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(report.category.icon, contentDescription = report.category.label, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Tarjeta inferior del reporte seleccionado
        Column(Modifier.fillMaxWidth().background(Color.White).padding(14.dp)) {
            Text("Reportes cercanos", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            selectedReport?.let { report ->
                ReportCard(report = report, onClick = { onReportClick(report) })
            }
        }
    }
}

// 9. PERFIL
@Composable
fun ProfileScreen(onOpenPosts: () -> Unit, onOpenSecrets: () -> Unit) {
    var notifications by remember { mutableStateOf(true) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(GrayBg).verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().background(GreenPrimary).padding(vertical = 26.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = GreenPrimary, modifier = Modifier.size(46.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("German Vanegas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("german.v@epn.edu.ec", color = Color(0xFFD0E8D8), fontSize = 14.sp)
        }

        Card(
            Modifier.padding(16.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                ProfileRow(Icons.Default.Person, "Mis datos") { infoMessage = "Usuario: German Vanegas (EPN)" }
                HorizontalDivider(color = GrayBorder)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, null, tint = TextSecondary)
                        Spacer(Modifier.width(12.dp))
                        Text("Notificaciones", fontSize = 15.sp)
                    }
                    Switch(
                        checked = notifications,
                        onCheckedChange = { notifications = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = GreenPrimary)
                    )
                }
                HorizontalDivider(color = GrayBorder)
                ProfileRow(Icons.Default.Cloud, "Publicaciones (API REST)", onOpenPosts)
                HorizontalDivider(color = GrayBorder)
                ProfileRow(Icons.Default.Lock, "Gestión de Secretos y Configuración", onOpenSecrets)
                HorizontalDivider(color = GrayBorder)
                ProfileRow(Icons.AutoMirrored.Filled.HelpOutline, "Ayuda y soporte") { infoMessage = "Soporte: soporte@mibarrio.ec" }
                HorizontalDivider(color = GrayBorder)
                ProfileRow(Icons.Default.Info, "Acerca de la app") { infoMessage = "Reportes Ciudadanos v1.0 (KMP)" }
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { infoMessage = "Sesión cerrada correctamente." },
                    border = BorderStroke(1.dp, RedDanger),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = RedDanger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión", color = RedDanger, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (infoMessage != null) {
            AlertDialog(
                onDismissRequest = { infoMessage = null },
                title = { Text("Información", fontWeight = FontWeight.Bold) },
                text = { Text(infoMessage!!) },
                confirmButton = {
                    Button(onClick = { infoMessage = null }, colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)) {
                        Text("Aceptar")
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = TextSecondary)
            Spacer(Modifier.width(12.dp))
            Text(title, fontSize = 15.sp)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextSecondary)
    }
}

// 10. CONFIRMACIÓN (Tras Create / Update)
@Composable
fun ConfirmationScreen(isUpdate: Boolean, onGoMyReports: () -> Unit, onGoExplore: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Color.White).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(120.dp).clip(CircleShape).background(GreenLightBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = GreenPrimary, modifier = Modifier.size(72.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(
            if (isUpdate) "¡Cambios guardados!" else "¡Reporte creado!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (isUpdate) "Tu reporte se ha actualizado correctamente." else "Tu reporte se ha registrado correctamente.",
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(34.dp))
        Button(
            onClick = onGoMyReports,
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Ver mis reportes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onGoExplore,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Volver a explorar", color = Color.Black, fontSize = 16.sp)
        }
    }
}