package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.ui.theme.*

@Composable
fun SesionesActivasScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
            Text("Tus dispositivos", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        SessionDeviceItem("iPhone 14", "SESIÓN ACTUAL · Tuxtla Gutiérrez, MX", true)
        Spacer(modifier = Modifier.height(12.dp))
        SessionDeviceItem("Samsung Galaxy A54", "25 oct 2026 · Tuxtla Gutiérrez, MX", false)
    }
}

@Composable
fun SessionDeviceItem(device: String, status: String, isCurrent: Boolean) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MotorLogSurface) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = if (isCurrent) MotorLogOrange else MotorLogTextSecondary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(device, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(status, fontSize = 10.sp, color = MotorLogTextSecondary)
            }
            if (!isCurrent) {
                Text("Cerrar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogError)
            }
        }
    }
}