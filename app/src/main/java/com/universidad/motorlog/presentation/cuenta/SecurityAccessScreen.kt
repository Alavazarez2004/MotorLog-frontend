package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun SeguridadAccesoScreen(navController: NavController) {
    var biometricsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
            Text("Seguridad y acceso", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MotorLogSurface) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Acceso biométrico", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Usar huella o rostro", fontSize = 11.sp, color = MotorLogTextSecondary)
                }
                Switch(checked = biometricsEnabled, onCheckedChange = { biometricsEnabled = it }, colors = SwitchDefaults.colors(checkedThumbColor = MotorLogOrange))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ProfileMenuItem(Icons.AutoMirrored.Filled.ArrowBack, "Cambiar contraseña") {}
        ProfileMenuItem(Icons.AutoMirrored.Filled.ArrowBack, "Sesiones activas") { navController.navigate(Screen.SesionesActivas.route) }
    }
}