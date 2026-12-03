package com.universidad.motorlog.presentation.garage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.data.model.VehicleResponse
import com.universidad.motorlog.data.remote.ApiConfig
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.ui.theme.*

@Composable
fun GarageScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val uiState by garageViewModel.uiState.collectAsState()
    val incomingTransfers by garageViewModel.incomingTransfers.collectAsState()

    LaunchedEffect(Unit) {
        garageViewModel.loadVehicles()
        garageViewModel.loadPendingTransfers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("MotorLog", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Mi garaje", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Text("Tus vehículos y su historial de mantenimiento.", fontSize = 12.sp, color = MotorLogTextSecondary)

        Spacer(modifier = Modifier.height(20.dp))

        if (incomingTransfers.isNotEmpty()) {
            val pending = incomingTransfers.first()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clickable {
                        garageViewModel.selectTransfer(pending)
                        navController.navigate(Screen.TransferenciaAutorizar.route)
                    },
                shape = RoundedCornerShape(12.dp),
                color = MotorLogOrange.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MotorLogOrange)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TRANSFERENCIA ENTRANTE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MotorLogOrange
                        )
                        Text(
                            text = "${pending.vehicleLabel} (${pending.vehicleYear})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MotorLogTextPrimary
                        )
                        Text(
                            text = "De: ${pending.fromUserName} · Toca para ingresar código",
                            fontSize = 11.sp,
                            color = MotorLogTextSecondary
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MotorLogOrange)
                }
            }
        }

        when (val state = uiState) {
            is GarageUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    PistonLoadingAnimation(message = "Cargando tus vehículos...")
                }
            }

            is GarageUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(state.message, color = MotorLogError, fontSize = 13.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { garageViewModel.loadVehicles() },
                        colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            is GarageUiState.Success -> {
                if (state.vehicles.isEmpty()) {
                    EmptyGarageContent(
                        onAddClick = { navController.navigate(Screen.AddVehicle.route) }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.vehicles) { vehicle ->
                            RealVehicleCard(
                                vehicle = vehicle,
                                onClick = {
                                    garageViewModel.selectVehicle(vehicle)
                                    navController.navigate(Screen.VehicleDetail.route)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { navController.navigate(Screen.AddVehicle.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Añadir vehículo", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyGarageContent(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(18.dp),
            color = MotorLogOrange.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MotorLogOrange,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            "Aún no tienes vehículos",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Registra tu primer carro o motocicleta para comenzar su bitácora de mantenimiento.",
            fontSize = 13.sp,
            color = MotorLogTextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Registrar mi primer vehículo", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RealVehicleCard(vehicle: VehicleResponse, onClick: () -> Unit) {
    val isMoto = vehicle.type?.contains("moto", ignoreCase = true) == true
    val icon = if (isMoto) Icons.Default.TwoWheeler else Icons.Default.DirectionsCar
    val fullPhotoUrl = ApiConfig.buildImageUrl(vehicle.photoUrl)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = MotorLogSurface,
        border = BorderStroke(1.dp, MotorLogBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (fullPhotoUrl != null) {
                AsyncImage(
                    model = fullPhotoUrl,
                    contentDescription = "${vehicle.make} ${vehicle.model}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MotorLogOrange.copy(alpha = 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = MotorLogOrange)
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${vehicle.make} ${vehicle.model}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MotorLogTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${vehicle.year} · ${vehicle.mileage} km",
                    fontSize = 12.sp,
                    color = MotorLogTextSecondary
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MotorLogTextSecondary)
        }
    }
}