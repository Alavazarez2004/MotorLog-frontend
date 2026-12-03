package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Info

@Composable
fun PerfilAjustesScreen(
    navController: NavController,
    sessionManager: SessionManager
) {
    val userName by sessionManager.userNameFlow.collectAsState(initial = "Usuario")
    val userEmail by sessionManager.userEmailFlow.collectAsState(initial = "")
    val biometricAccounts by sessionManager.biometricAccountsFlow.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var showPersonalDataDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val currentEmail = userEmail?.trim()?.lowercase().orEmpty()
    val hasBiometrics = currentEmail.isNotBlank() &&
            biometricAccounts.any { it.email.equals(currentEmail, ignoreCase = true) }

    val displayName = userName?.takeIf { it.isNotBlank() } ?: "Usuario MotorLog"
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "ML" }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Acerca de MotorLog", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Versión: 1.0.0 (MotorLog Mobile)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Plataforma: Android (Jetpack Compose) + Spring Boot 3.2.5 / MySQL", fontSize = 12.sp, color = MotorLogTextSecondary)
                    Text("Proyecto académico: Bitácora vehicular, mantenimiento y traspaso verificable.", fontSize = 12.sp, color = MotorLogTextPrimary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Cerrar", color = MotorLogOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPersonalDataDialog) {
        AlertDialog(
            onDismissRequest = { showPersonalDataDialog = false },
            title = { Text("Datos personales", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nombre registrado:", fontSize = 11.sp, color = MotorLogTextSecondary)
                    Text(displayName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Correo electrónico:", fontSize = 11.sp, color = MotorLogTextSecondary)
                    Text(
                        text = currentEmail.ifBlank { "No disponible en la sesión actual" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MotorLogTextPrimary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPersonalDataDialog = false }) {
                    Text("Cerrar", color = MotorLogOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacidad del historial", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Tu garaje y bitácora de intervenciones están asociados únicamente a tu cuenta autenticada. " +
                            "El traspaso de propiedad de un vehículo requiere confirmación mediante código OTP antes de cambiar de propietario.",
                    fontSize = 13.sp,
                    color = MotorLogTextPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Entendido", color = MotorLogOrange, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("MotorLog", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Perfil y ajustes", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MotorLogSurface
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(48.dp), shape = CircleShape, color = MotorLogTextPrimary) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(initials, color = MotorLogSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(displayName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                        if (currentEmail.isNotBlank()) {
                            Text(currentEmail, fontSize = 12.sp, color = MotorLogTextSecondary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Estado de huella vinculada a esta cuenta
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MotorLogSurface
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = if (hasBiometrics) MotorLogOrange else MotorLogTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Acceso con huella", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
                        Text(
                            text = if (hasBiometrics) "Vinculada a esta cuenta" else "No vinculada en este dispositivo",
                            fontSize = 11.sp,
                            color = MotorLogTextSecondary
                        )
                    }
                    if (hasBiometrics) {
                        TextButton(onClick = { sessionManager.removeBiometricAccount(currentEmail) }) {
                            Text("Desvincular", fontSize = 12.sp, color = MotorLogError, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ProfileMenuItem(Icons.Default.Info, "Acerca de") {
                showAboutDialog = true
            }

            ProfileMenuItem(Icons.Default.Person, "Datos personales") {
                showPersonalDataDialog = true
            }
            ProfileMenuItem(Icons.Default.Lock, "Seguridad y acceso") {
                navController.navigate(Screen.SeguridadAcceso.route)
            }
            ProfileMenuItem(Icons.Default.Shield, "Privacidad del historial") {
                showPrivacyDialog = true
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("¿Salir de MotorLog?", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                sessionManager.clearSession()
                                navController.navigate(Screen.Welcome.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MotorLogError)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cerrar sesión", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = MotorLogSurface
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MotorLogTextSecondary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MotorLogTextSecondary)
        }
    }
}