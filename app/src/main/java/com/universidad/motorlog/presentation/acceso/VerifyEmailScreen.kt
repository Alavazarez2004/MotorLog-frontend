package com.universidad.motorlog.presentation.acceso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun VerifyEmailScreen(navController: NavController) {
    val otpValues = remember { mutableStateListOf("4", "8", "2", "", "", "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text("VERIFICAR CORREO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Confirma que eres tú.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("Enviamos un código de 6 dígitos a al••••@gmail.com.", fontSize = 13.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            // Icono sobre estilo Figma
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = MotorLogOrange.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = MotorLogOrange)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("CÓDIGO DE VERIFICACIÓN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(10.dp))

            // Casillas OTP (6 dígitos)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                otpValues.indices.forEach { index ->
                    OutlinedTextField(
                        value = otpValues[index],
                        onValueChange = { if (it.length <= 1) otpValues[index] = it },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MotorLogSurface,
                            unfocusedContainerColor = MotorLogSurface,
                            focusedBorderColor = MotorLogOrange
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("El código vence en 10 minutos.", fontSize = 11.sp, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Reenviar código", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MotorLogOrange)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Cambiar correo electrónico", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MotorLogOrange)

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = { navController.navigate(Screen.Biometrics.route) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Verificar correo", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}