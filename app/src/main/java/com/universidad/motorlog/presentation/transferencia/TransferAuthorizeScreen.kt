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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun TransferenciaAutorizarScreen(navController: NavController) {
    val otpValues = remember { mutableStateListOf("4", "8", "2", "1", "9", "6") }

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
            Text("Autoriza la solicitud.", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("Enviamos un código de seguridad a tu correo para autorizar la transferencia.", fontSize = 12.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                otpValues.indices.forEach { index ->
                    OutlinedTextField(
                        value = otpValues[index],
                        onValueChange = { if (it.length <= 1) otpValues[index] = it },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
                    )
                }
            }
        }

        Button(
            onClick = { navController.navigate(Screen.TransferenciaPendiente.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Autorizar y enviar solicitud", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}