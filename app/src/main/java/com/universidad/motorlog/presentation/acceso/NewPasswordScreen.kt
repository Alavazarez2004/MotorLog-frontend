package com.universidad.motorlog.presentation.acceso

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun NewPasswordScreen(navController: NavController) {
    var newPassword by remember { mutableStateOf("••••••••••••") }
    var confirmPassword by remember { mutableStateOf("••••••••••••") }
    var passwordVisible by remember { mutableStateOf(false) }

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
                Text("RECUPERACIÓN · 2 DE 2", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Una nueva contraseña.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("El código fue verificado. Elige una contraseña que no hayas usado antes.", fontSize = 13.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            Text("Nueva contraseña", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null, tint = MotorLogTextSecondary)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Confirmar contraseña", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                visualTransformation = PasswordVisualTransformation(),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Indicadores de requisitos
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                RequirementItem("12 caracteres o más", isMet = true)
                RequirementItem("Incluye letras y números", isMet = true)
                RequirementItem("Las contraseñas coinciden", isMet = true)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate(Screen.Login.route) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Ir a iniciar sesión", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RequirementItem(text: String, isMet: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (isMet) MotorLogSuccess else MotorLogTextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = MotorLogTextPrimary)
    }
}