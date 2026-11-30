package com.universidad.motorlog.presentation.transferencia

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
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaConfirmarScreen(navController: NavController) {
    var newOwnerEmail by remember { mutableStateOf("maria.lopez@gmail.com") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar") }
            Spacer(modifier = Modifier.height(12.dp))
            Text("El historial también viaja.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Inicia la transferencia de tu vehículo a su nuevo dueño.", fontSize = 12.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(20.dp))

            Text("Correo del nuevo propietario", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = newOwnerEmail,
                onValueChange = { newOwnerEmail = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )
        }

        Button(
            onClick = { navController.navigate(Screen.TransferenciaAutorizar.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Confirmar y solicitar código", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}