package com.universidad.motorlog.presentation.garage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.MaintenanceViewModel
import com.universidad.motorlog.ui.theme.*
import com.universidad.motorlog.data.remote.ApiConfig
@Composable
fun VehicleDetailScreen(
    navController: NavController,
    garageViewModel: GarageViewModel,
    maintenanceViewModel: MaintenanceViewModel
) {
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val current = vehicle

    if (current == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No se seleccionó ningún vehículo", color = MotorLogTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
                ) {
                    Text("Volver al garaje")
                }
            }
        }
        return
    }

    val isMoto = current.type?.contains("moto", ignoreCase = true) == true
    val tipoLabel = if (isMoto) "Moto" else "Carro"
    val fallbackIcon = if (isMoto) Icons.Default.TwoWheeler else Icons.Default.DirectionsCar
    val serverBase = ApiConfig.BASE_URL.trimEnd('/')
    val fullPhotoUrl = current.photoUrl?.takeIf { it.isNotBlank() }?.let { url ->
        if (url.startsWith("http")) url else "$serverBase$url"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            IconButton(onClick = { navController.navigate(Screen.EditVehicle.route) }) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MotorLogOrange)
            }
        }

        Text(
            text = "${current.make} ${current.model}",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextPrimary
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (fullPhotoUrl != null) {
            AsyncImage(
                model = fullPhotoUrl,
                contentDescription = "${current.make} ${current.model}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                shape = RoundedCornerShape(14.dp),
                color = MotorLogSurface,
                border = BorderStroke(1.dp, MotorLogBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MotorLogOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SpecBadge(title = "TIPO", value = tipoLabel, modifier = Modifier.weight(1f))
            SpecBadge(title = "AÑO", value = current.year.toString(), modifier = Modifier.weight(1f))
            SpecBadge(title = "KILOMETRAJE", value = "${current.mileage} km", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                maintenanceViewModel.startNewDraft(defaultMileage = current.mileage)
                navController.navigate(Screen.IntervencionDatos.route)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("+ Añadir intervención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { navController.navigate(Screen.Bitacora.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Ver bitácora completa", color = MotorLogTextPrimary, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { navController.navigate(Screen.TransferenciaConfirmar.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MotorLogOrange)
        ) {
            Text("Transferir vehículo", color = MotorLogOrange, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SpecBadge(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MotorLogSurface,
        border = BorderStroke(1.dp, MotorLogBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        }
    }
}