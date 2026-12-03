package com.universidad.motorlog.presentation.transferencia

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaAutorizarScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val transfer by garageViewModel.activeTransfer.collectAsState()
    val serverError by garageViewModel.actionError.collectAsState()
    val isLoading by garageViewModel.isTransferLoading.collectAsState()

    val otpValues = remember { mutableStateListOf("", "", "", "", "", "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val vehicleInfo = transfer?.let { "${it.vehicleLabel} (${it.vehicleYear})" } ?: "el vehículo"
    val senderInfo = transfer?.fromUserName ?: "el propietario actual"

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
            Text("Aceptar vehículo.", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text(
                text = "Ingresa el código de 6 dígitos que recibió $senderInfo en su correo para recibir $vehicleInfo en tu garaje.",
                fontSize = 12.sp,
                color = MotorLogTextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                otpValues.indices.forEach { index ->
                    OutlinedTextField(
                        value = otpValues[index],
                        onValueChange = { input ->
                            val digit = input.filter { it.isDigit() }.take(1)
                            otpValues[index] = digit
                            errorMsg = null
                            garageViewModel.clearActionError()
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = LocalTextStyle.current.copy(
                            textAlign = TextAlign.Center,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MotorLogSurface,
                            unfocusedContainerColor = MotorLogSurface
                        )
                    )
                }
            }

            val activeError = errorMsg ?: serverError
            if (activeError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(activeError, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Button(
            enabled = !isLoading,
            onClick = {
                val currentTransfer = transfer
                val fullCode = otpValues.joinToString("")
                if (fullCode.length < 6) {
                    errorMsg = "Completa los 6 dígitos del código"
                } else if (currentTransfer != null) {
                    garageViewModel.acceptVehicleTransfer(currentTransfer.id, fullCode) {
                        navController.navigate(Screen.Garage.route) {
                            popUpTo(Screen.Garage.route) { inclusive = true }
                        }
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
                text = if (isLoading) "Validando código..." else "Confirmar y recibir vehículo",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}