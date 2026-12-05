package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionRevisionScreen(
    navController: NavController,
    garageViewModel: GarageViewModel,
    maintenanceViewModel: MaintenanceViewModel
) {
    val context = LocalContext.current
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val draft by maintenanceViewModel.draft.collectAsState()
    val isSaving by maintenanceViewModel.isSaving.collectAsState()
    val error by maintenanceViewModel.actionError.collectAsState()

    val currentVehicle = vehicle ?: return

    if (isSaving) {
        Box(modifier = Modifier.fillMaxSize().background(MotorLogBackground), contentAlignment = Alignment.Center) {
            PistonLoadingAnimation(message = "Guardando en tu bitácora...")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }

            Text("Todo listo para registrar.", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            StepperHeader(currentStep = 4)
            Spacer(modifier = Modifier.height(16.dp))

            SummaryBlock(
                "DATOS BÁSICOS",
                listOf(
                    "Vehículo" to "${currentVehicle.make} ${currentVehicle.model}",
                    "Categoría" to draft.categoryUi,
                    "Título" to draft.title,
                    "Fecha" to draft.date,
                    "Kilometraje" to "${draft.mileage} km"
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            SummaryBlock(
                "DETALLES Y EVIDENCIAS",
                listOf(
                    "Referencia" to draft.partNumbers.ifBlank { "No especificada" },
                    "Proveedor" to draft.provider.ifBlank { "No especificado" },
                    "Coste" to if (draft.cost.isNotBlank()) "$${draft.cost} MXN" else "No especificado",
                    "Mecánico" to draft.mechanicName.ifBlank { "No especificado" },
                    "Calificación" to (draft.mechanicRating?.let { "$it / 5 ★" } ?: "Sin calificar"),
                    "Evidencias" to "${draft.evidenceUris.size} foto(s) adjunta(s)"
                )
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(error!!, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Button(
            onClick = {
                maintenanceViewModel.submitDraft(
                    vehicleId = currentVehicle.id,
                    context = context,
                    onSuccess = {
                        val newMileage = draft.mileage.toIntOrNull() ?: currentVehicle.mileage
                        if (newMileage > currentVehicle.mileage) {
                            garageViewModel.selectVehicle(currentVehicle.copy(mileage = newMileage))
                            garageViewModel.loadVehicles()
                        }
                        navController.navigate(Screen.IntervencionDetalle.route) {
                            popUpTo(Screen.IntervencionDatos.route) { inclusive = true }
                        }
                    }
                )
            },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Guardar intervención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SummaryBlock(title: String, items: List<Pair<String, String>>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MotorLogSurface,
        border = BorderStroke(1.dp, MotorLogBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, fontSize = 12.sp, color = MotorLogTextSecondary)
                    Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}