package com.universidad.motorlog.presentation.acceso

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.remote.MotorLogApiService
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    navController: NavController,
    apiService: MotorLogApiService
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableIntStateOf(1) }
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var alertMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    if (alertMessage != null) {
        AlertDialog(
            onDismissRequest = { alertMessage = null },
            title = { Text("Aviso", fontWeight = FontWeight.Bold) },
            text = { Text(alertMessage!!) },
            confirmButton = {
                TextButton(onClick = { alertMessage = null }) {
                    Text("Entendido", color = MotorLogOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            PistonLoadingAnimation(message = if (step == 1) "Validando correo y enviando código..." else "Actualizando contraseña...")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp)
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Recuperar contraseña", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Text(
            text = if (step == 1) "Ingresa el correo registrado de tu cuenta para enviarte un código de verificación."
            else "Ingresa el código de 6 dígitos que enviamos a $email y tu nueva contraseña.",
            fontSize = 13.sp,
            color = MotorLogTextSecondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (step == 1) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val cleanEmail = email.trim().lowercase()
                    if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                        alertMessage = "Ingresa un correo electrónico con formato válido."
                        return@Button
                    }
                    scope.launch {
                        isLoading = true
                        try {
                            val res = apiService.forgotPassword(mapOf("email" to cleanEmail))
                            if (res.isSuccessful) {
                                step = 2
                                Toast.makeText(context, "Código enviado a tu correo", Toast.LENGTH_SHORT).show()
                            } else if (res.code() == 404) {
                                alertMessage = "No existe una cuenta registrada con ese correo."
                            } else {
                                alertMessage = "No se pudo enviar el código (${res.code()})."
                            }
                        } catch (e: Exception) {
                            alertMessage = "Error de conexión: ${e.message}"
                        } finally {
                            isLoading = false
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Enviar código", fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) code = it },
                label = { Text("Código de verificación (6 dígitos)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("Nueva contraseña (mínimo 6 caracteres)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    when {
                        code.length != 6 -> alertMessage = "El código debe tener exactamente 6 dígitos."
                        newPassword.length < 6 -> alertMessage = "La nueva contraseña debe tener al menos 6 caracteres."
                        else -> {
                            scope.launch {
                                isLoading = true
                                try {
                                    val res = apiService.resetPassword(
                                        mapOf(
                                            "email" to email.trim().lowercase(),
                                            "code" to code.trim(),
                                            "newPassword" to newPassword
                                        )
                                    )
                                    if (res.isSuccessful) {
                                        Toast.makeText(context, "Contraseña actualizada. Ya puedes iniciar sesión.", Toast.LENGTH_LONG).show()
                                        navController.popBackStack()
                                    } else {
                                        alertMessage = "El código es incorrecto o ya expiró."
                                    }
                                } catch (e: Exception) {
                                    alertMessage = "Error de conexión: ${e.message}"
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Restablecer contraseña", fontWeight = FontWeight.Bold)
            }
        }
    }
}