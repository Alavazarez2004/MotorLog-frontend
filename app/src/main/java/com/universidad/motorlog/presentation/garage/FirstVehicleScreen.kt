package com.universidad.motorlog.presentation.garage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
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
fun FirstVehicleScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("MotorLog", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Bienvenido, Alonso.", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("Este es tu garaje. Empieza agregando tu primer vehículo.", fontSize = 13.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(32.dp))

            // Card estado vacío
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MotorLogSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MotorLogBackground
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = MotorLogTextSecondary, modifier = Modifier.size(36.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Aún no hay vehículos", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Empieza con uno solo. Después podrás añadir más, sus fotos y sus evidencias.", fontSize = 12.sp, color = MotorLogTextSecondary)
                }
            }
        }

        Button(
            onClick = { navController.navigate(Screen.AddVehicle.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("+ Registrar mi primer vehículo", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}