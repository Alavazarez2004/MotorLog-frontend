package com.universidad.motorlog.presentation.transferencia

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaConfirmarScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val serverError by garageViewModel.actionError.collectAsState()
    val isLoading by garageViewModel.isTransferLoading.collectAsState()
    var newOwnerEmail by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        garageViewModel.clearActionError()
    }

    val vehicleLabel = vehicle?.let { "${it.make} ${it.model} (${it.year})" } ?: "vehículo seleccionado"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("El historial también viaja.", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text(
                text = "Inicia la transferencia de $vehicleLabel. Enviaremos un código de seguridad a tu correo para que lo compartas con el comprador.",
                fontSize = 12.sp,
                color = MotorLogTextSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text("Correo del nuevo propietario", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = newOwnerEmail,
                onValueChange = {
                    newOwnerEmail = it
                    errorMsg = null
                    garageViewModel.clearActionError()
                },
                placeholder = { Text("Ej. comprador@correo.com", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            val activeError = errorMsg ?: serverError
            if (activeError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(activeError, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Button(
            enabled = !isLoading,
            onClick = {
                val target = newOwnerEmail.trim()
                val current = vehicle
                if (!Patterns.EMAIL_ADDRESS.matcher(target).matches()) {
                    errorMsg = "Ingresa un correo electrónico válido"
                } else if (current != null) {
                    garageViewModel.requestVehicleTransfer(current.id, target) {
                        navController.navigate(Screen.TransferenciaPendiente.route)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text(
                text = if (isLoading) "Enviando código..." else "Iniciar transferencia y recibir código",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}