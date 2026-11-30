package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionVisorScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("EVIDENCIA · 1 DE 2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
                IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.Close, contentDescription = null) }
            }

            Text("Montaje de luces auxiliares", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Imagen Principal grande
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color.DarkGray, RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text("MONTAJE-LED.JPG · 2.4 MB", fontSize = 10.sp, color = MotorLogTextSecondary)
            Text("Soporte frontal y recorrido visible del cableado.", fontSize = 12.sp)
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Volver a la intervención", color = MotorLogTextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}