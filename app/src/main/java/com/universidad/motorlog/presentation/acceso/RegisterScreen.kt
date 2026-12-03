package com.universidad.motorlog.presentation.acceso

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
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
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.ui.theme.*

private fun detectarErrorNombre(input: String, esEnvioFinal: Boolean): String? {
    if (esEnvioFinal && input.isBlank()) {
        return "Debes ingresar tu nombre completo."
    }
    if (input.any { it.isDigit() }) {
        return "No puedes ingresar números en el nombre."
    }
    if (input.any { it in "áéíóúÁÉÍÓÚüÜñÑàèìòùÀÈÌÒÙ" }) {
        return "No puedes ingresar tildes ni caracteres especiales en el nombre."
    }
    if (input.contains("  ")) {
        return "No puedes ingresar doble espacio o más."
    }
    if (input.any { !it.isLetter() && it != ' ' }) {
        return "No puedes ingresar símbolos en el nombre."
    }
    if (esEnvioFinal && !input.trim().matches(Regex("^[a-zA-Z]+( [a-zA-Z]+)*$"))) {
        return "Usa solo letras sin tildes y un espacio entre cada palabra."
    }
    return null
}

@Composable
fun RegisterScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var alertMessage by remember { mutableStateOf<String?>(null) }

    val uiState by authViewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            authViewModel.resetState()
            navController.navigate(Screen.Biometrics.route) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    }

    if (alertMessage != null) {
        AlertDialog(
            onDismissRequest = { alertMessage = null },
            title = { Text("Dato no permitido", fontWeight = FontWeight.Bold) },
            text = { Text(alertMessage!!) },
            confirmButton = {
                TextButton(onClick = { alertMessage = null }) {
                    Text("Entendido", color = MotorLogOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (uiState is AuthUiState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            PistonLoadingAnimation(message = "Creando tu cuenta...")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text("REGISTRO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Abre tu garaje.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("Crea tu cuenta para llevar el historial completo de tus vehículos.", fontSize = 13.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(24.dp))

            // Nombre completo con alerta ante números, símbolos, tildes o doble espacio
            Text("Nombre completo", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { input ->
                    val error = detectarErrorNombre(input, esEnvioFinal = false)
                    if (error != null) {
                        alertMessage = error
                    } else {
                        name = input
                    }
                    if (uiState is AuthUiState.Error) authViewModel.resetState()
                },
                placeholder = { Text("Miguel Angel", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                trailingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MotorLogTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Correo electrónico
            Text("Correo electrónico", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { input ->
                    email = input.trim()
                    if (uiState is AuthUiState.Error) authViewModel.resetState()
                },
                placeholder = { Text("ejemplo@correo.com", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                trailingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MotorLogTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Contraseña
            Text("Contraseña", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (uiState is AuthUiState.Error) authViewModel.resetState()
                },
                placeholder = { Text("Mínimo 6 caracteres", fontSize = 13.sp) },
                supportingText = {
                    Text(
                        text = "Mínimo 6 caracteres (${password.length}/6)",
                        fontSize = 11.sp,
                        color = if (password.length >= 6) MotorLogTextSecondary else MotorLogError
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(image, contentDescription = null, tint = MotorLogTextSecondary)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MotorLogError.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = (uiState as AuthUiState.Error).message,
                        color = MotorLogError,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val errorNombre = detectarErrorNombre(name, esEnvioFinal = true)
                    when {
                        errorNombre != null -> alertMessage = errorNombre
                        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                            alertMessage = "Ingresa un correo electrónico válido (ejemplo@dominio.com)."
                        password.length < 6 ->
                            alertMessage = "La contraseña debe tener al menos 6 caracteres."
                        else -> authViewModel.register(name.trim(), email.trim().lowercase(), password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Crear cuenta", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("¿Ya tienes cuenta? ", fontSize = 12.sp, color = MotorLogTextSecondary)
            Text(
                "Iniciar sesión",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogOrange,
                modifier = Modifier.clickable { navController.navigate(Screen.Login.route) }
            )
        }
    }
}