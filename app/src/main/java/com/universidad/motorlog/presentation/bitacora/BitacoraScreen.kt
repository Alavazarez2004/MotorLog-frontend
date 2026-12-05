package com.universidad.motorlog.presentation.bitacora

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.data.remote.ApiConfig
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.presentation.intervencion.BitacoraUiState
import com.universidad.motorlog.presentation.intervencion.MaintenanceViewModel
import com.universidad.motorlog.ui.theme.*

@Composable
fun BitacoraScreen(
    navController: NavController,
    garageViewModel: GarageViewModel,
    maintenanceViewModel: MaintenanceViewModel
) {
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val bitacoraState by maintenanceViewModel.bitacoraState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todas") }

    val currentVehicle = vehicle
    if (currentVehicle == null) {
        Box(modifier = Modifier.fillMaxSize().background(MotorLogBackground), contentAlignment = Alignment.Center) {
            Text("Selecciona un vehículo primero", color = MotorLogTextSecondary)
        }
        return
    }

    LaunchedEffect(currentVehicle.id) {
        maintenanceViewModel.loadLogs(currentVehicle.id)
    }

    val isMoto = currentVehicle.type?.contains("moto", ignoreCase = true) == true
    val vehicleIcon = if (isMoto) Icons.Default.TwoWheeler else Icons.Default.DirectionsCar
    val serverBase = ApiConfig.BASE_URL.trimEnd('/')
    val vehiclePhotoUrl = currentVehicle.photoUrl?.takeIf { it.isNotBlank() }?.let { url ->
        if (url.startsWith("http")) url else "$serverBase$url"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 84.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text(
                    text = "${currentVehicle.make} ${currentVehicle.model}".uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MotorLogTextSecondary
                )
            }

            Text("Bitácora", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(12.dp))

            // Tarjeta vehículo cabecera real
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MotorLogSurface,
                border = BorderStroke(1.dp, MotorLogBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (vehiclePhotoUrl != null) {
                        AsyncImage(
                            model = vehiclePhotoUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(MotorLogOrange.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(vehicleIcon, contentDescription = null, tint = MotorLogOrange)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${currentVehicle.make} ${currentVehicle.model}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("${currentVehicle.year} · ${currentVehicle.mileage} km", fontSize = 11.sp, color = MotorLogTextSecondary)
                    }
                    Icon(vehicleIcon, contentDescription = null, tint = MotorLogTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (val state = bitacoraState) {
                is BitacoraUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                        PistonLoadingAnimation(message = "Cargando historial...")
                    }
                }

                is BitacoraUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.message, color = MotorLogError, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { maintenanceViewModel.loadLogs(currentVehicle.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                is BitacoraUiState.Success -> {
                    if (state.logs.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = MotorLogOrange.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Build, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(30.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Bitácora sin registros",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MotorLogTextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Aún no tienes intervenciones registradas para ${currentVehicle.make} ${currentVehicle.model}. Añade tu primer mantenimiento o modificación abajo.",
                                fontSize = 12.sp,
                                color = MotorLogTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text("Buscar en este vehículo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Título, pieza, referencia o proveedor", fontSize = 12.sp) },
                            trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MotorLogSurface,
                                unfocusedContainerColor = MotorLogSurface
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChipItem("Todas · ${state.logs.size}", selectedFilter == "Todas") { selectedFilter = "Todas" }
                            FilterChipItem("Preventiva", selectedFilter == "Preventiva") { selectedFilter = "Preventiva" }
                            FilterChipItem("Correctiva", selectedFilter == "Correctiva") { selectedFilter = "Correctiva" }
                            FilterChipItem("Modif.", selectedFilter == "Modif.") { selectedFilter = "Modif." }
                        }

                        val filteredLogs = state.logs.filter { item ->
                            val matchesCategory = when (selectedFilter) {
                                "Preventiva" -> item.category.equals("PREVENTIVO", ignoreCase = true)
                                "Correctiva" -> item.category.equals("CORRECTIVO", ignoreCase = true)
                                "Modif." -> item.category.equals("MODIFICACION", ignoreCase = true)
                                else -> true
                            }
                            val q = searchQuery.trim()
                            val matchesQuery = q.isBlank() ||
                                    item.title.contains(q, ignoreCase = true) ||
                                    (item.partNumbers?.contains(q, ignoreCase = true) == true) ||
                                    (item.provider?.contains(q, ignoreCase = true) == true) ||
                                    (item.description?.contains(q, ignoreCase = true) == true)
                            matchesCategory && matchesQuery
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text("MÁS RECIENTE PRIMERO (${filteredLogs.size})", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))

                        if (filteredLogs.isEmpty()) {
                            Text(
                                text = "Ninguna intervención coincide con tu búsqueda o filtro.",
                                fontSize = 12.sp,
                                color = MotorLogTextSecondary,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        } else {
                            filteredLogs.forEach { logItem ->
                                val isMod = logItem.category.equals("MODIFICACION", ignoreCase = true)
                                val labelCat = MaintenanceViewModel.categoryApiToUi(logItem.category)
                                val evCount = logItem.evidenceUrls.size
                                val evText = when (evCount) {
                                    0 -> "Sin evidencias"
                                    1 -> "1 evidencia"
                                    else -> "$evCount evidencias"
                                }
                                val providerText = logItem.provider?.takeIf { it.isNotBlank() } ?: "Registro personal"

                                TimelineCard(
                                    category = labelCat,
                                    title = logItem.title,
                                    dateInfo = "${logItem.date} · ${logItem.mileage} km",
                                    details = "$evText · $providerText",
                                    icon = if (isMod) Icons.Default.FlashOn else Icons.Default.Build,
                                    badgeBg = if (isMod) MotorLogOrange.copy(alpha = 0.15f) else Color(0xFFE8EAEF),
                                    badgeTextColor = if (isMod) MotorLogOrange else MotorLogTextSecondary,
                                    onClick = {
                                        maintenanceViewModel.selectLog(logItem, fromCreation = false)
                                        navController.navigate(Screen.IntervencionDetalle.route)
                                    }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                maintenanceViewModel.startNewDraft(defaultMileage = currentVehicle.mileage)
                navController.navigate(Screen.IntervencionDatos.route)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp)
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Añadir intervención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FilterChipItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MotorLogOrange.copy(alpha = 0.15f) else Color(0xFFEEEEEE)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MotorLogOrange else MotorLogTextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TimelineCard(
    category: String,
    title: String,
    dateInfo: String,
    details: String,
    icon: ImageVector,
    badgeBg: Color,
    badgeTextColor: Color,
    onClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(24.dp).padding(top = 4.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface,
            border = BorderStroke(1.dp, MotorLogBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                        Text(category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeTextColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MotorLogTextSecondary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(dateInfo, fontSize = 10.sp, color = MotorLogTextSecondary)
                Text(details, fontSize = 10.sp, color = MotorLogTextSecondary)
            }
        }
    }
}