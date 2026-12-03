package com.universidad.motorlog.presentation.historial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.model.MaintenanceLogResponse
import com.universidad.motorlog.data.model.VehicleResponse
import com.universidad.motorlog.data.repository.MaintenanceRepository
import com.universidad.motorlog.data.repository.VehicleRepository
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.presentation.intervencion.MaintenanceViewModel
import com.universidad.motorlog.ui.theme.*

private data class GlobalLogItem(
    val vehicle: VehicleResponse,
    val log: MaintenanceLogResponse
)

@Composable
fun HistorialSearchScreen(
    navController: NavController,
    vehicleRepository: VehicleRepository,
    maintenanceRepository: MaintenanceRepository,
    garageViewModel: GarageViewModel,
    maintenanceViewModel: MaintenanceViewModel
) {
    var query by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var allEntries by remember { mutableStateOf<List<GlobalLogItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        val vehiclesResult = vehicleRepository.getVehicles()
        vehiclesResult.onSuccess { vehicles ->
            val combined = mutableListOf<GlobalLogItem>()
            for (v in vehicles) {
                maintenanceRepository.getLogsByVehicle(v.id).onSuccess { logs ->
                    logs.forEach { log ->
                        combined.add(GlobalLogItem(vehicle = v, log = log))
                    }
                }
            }
            allEntries = combined.sortedByDescending { it.log.date }
        }.onFailure { err ->
            errorMessage = err.message ?: "Error al cargar el historial"
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("MotorLog", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Encuentra ese detalle.", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Text("Busca piezas, referencias o proveedores en toda tu bitácora.", fontSize = 12.sp, color = MotorLogTextSecondary)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Ej. filtro, aceite, refaccionaria, vehículo...", fontSize = 12.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpiar")
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MotorLogSurface,
                unfocusedContainerColor = MotorLogSurface
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PistonLoadingAnimation(message = "Buscando en tus bitácoras...")
                }
            }

            errorMessage != null -> {
                Text(
                    text = errorMessage!!,
                    color = MotorLogError,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            }

            allEntries.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MotorLogOrange.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Aún no tienes historial", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Cuando registres intervenciones en cualquiera de tus vehículos aparecerán aquí para buscarlas al instante.",
                        fontSize = 12.sp,
                        color = MotorLogTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                val q = query.trim()
                val filtered = if (q.isBlank()) {
                    allEntries
                } else {
                    allEntries.filter { item ->
                        val vehicleName = "${item.vehicle.make} ${item.vehicle.model}"
                        item.log.title.contains(q, ignoreCase = true) ||
                                vehicleName.contains(q, ignoreCase = true) ||
                                (item.log.partNumbers?.contains(q, ignoreCase = true) == true) ||
                                (item.log.provider?.contains(q, ignoreCase = true) == true) ||
                                (item.log.description?.contains(q, ignoreCase = true) == true) ||
                                (item.log.compatibility?.contains(q, ignoreCase = true) == true)
                    }
                }

                Text(
                    text = "RESULTADOS (${filtered.size})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MotorLogTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (filtered.isEmpty()) {
                    Text(
                        text = "No se encontraron registros que coincidan con \"$q\".",
                        fontSize = 12.sp,
                        color = MotorLogTextSecondary,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    filtered.forEach { item ->
                        val vehicleLabel = "${item.vehicle.make} ${item.vehicle.model} · ${item.log.mileage} km · ${item.log.date}"
                        val providerLabel = buildString {
                            append(MaintenanceViewModel.categoryApiToUi(item.log.category))
                            item.log.provider?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                            item.log.partNumbers?.takeIf { it.isNotBlank() }?.let { append(" · Ref: $it") }
                        }

                        SearchResultCard(
                            title = item.log.title,
                            vehicle = vehicleLabel,
                            provider = providerLabel,
                            onClick = {
                                garageViewModel.selectVehicle(item.vehicle)
                                maintenanceViewModel.selectLog(item.log, fromCreation = false)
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

@Composable
fun SearchResultCard(
    title: String,
    vehicle: String,
    provider: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = MotorLogSurface,
        border = BorderStroke(1.dp, MotorLogBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(vehicle, fontSize = 11.sp, color = MotorLogTextSecondary)
            Text(provider, fontSize = 11.sp, color = MotorLogOrange, fontWeight = FontWeight.Medium)
        }
    }
}