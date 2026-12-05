package com.universidad.motorlog.presentation.transferencia

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaPendienteScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val transfer by garageViewModel.activeTransfer.collectAsState()
    val isLoading by garageViewModel.isTransferLoading.collectAsState()

    val vehicleName = transfer?.vehicleLabel ?: "tu vehículo"
    val buyerEmail = transfer?.toUserEmail ?: "el comprador"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Solicitud enviada.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MotorLogOrange.copy(alpha = 0.1f)
            ) {
                Text(
                    text = "Pendiente de aceptación por $buyerEmail",
                    modifier = Modifier.padding(14.dp),
                    color = MotorLogOrange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Revisa tu correo electrónico: te enviamos un código de 6 dígitos. Compártelo con el comprador para que pueda aceptar $vehicleName y su bitácora en su cuenta.",
                fontSize = 13.sp,
                color = MotorLogTextSecondary
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    navController.navigate(Screen.Garage.route) {
                        popUpTo(Screen.Garage.route) { inclusive = false }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Volver al garaje", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            val currentTransferId = transfer?.id
            if (currentTransferId != null) {
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        garageViewModel.cancelVehicleTransfer(currentTransferId) {
                            navController.navigate(Screen.Garage.route) {
                                popUpTo(Screen.Garage.route) { inclusive = false }
                            }
                        }
                    }
                ) {
                    Text("Cancelar solicitud de transferencia", color = MotorLogError, fontSize = 12.sp)
                }
            }
        }
    }
}