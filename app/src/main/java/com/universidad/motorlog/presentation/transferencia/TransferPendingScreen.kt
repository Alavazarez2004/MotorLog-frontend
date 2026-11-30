package com.universidad.motorlog.presentation.transferencia

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaPendienteScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Solicitud enviada.", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MotorLogOrange.copy(alpha = 0.1f)) {
                Text("Pendiente de aceptación", modifier = Modifier.padding(14.dp), color = MotorLogOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("María recibirá una invitación para aceptar el historial completo de Toyota Hilux.", fontSize = 12.sp, color = MotorLogTextSecondary)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { navController.navigate(Screen.Garage.route) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Volver al garaje", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = { navController.navigate(Screen.Garage.route) }) {
                Text("Cancelar solicitud de transferencia", color = MotorLogError, fontSize = 12.sp)
            }
        }
    }
}