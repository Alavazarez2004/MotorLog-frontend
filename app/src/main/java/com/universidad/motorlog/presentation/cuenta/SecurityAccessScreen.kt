package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun SeguridadAccesoScreen(
    navController: NavController,
    sessionManager: SessionManager
) {
    val userEmail by sessionManager.userEmailFlow.collectAsState(initial = "")
    val userName by sessionManager.userNameFlow.collectAsState(initial = "")
    val biometricAccounts by sessionManager.biometricAccountsFlow.collectAsState()

    val currentEmail = userEmail?.trim()?.lowercase().orEmpty()
    val biometricsEnabled = currentEmail.isNotBlank() &&
            biometricAccounts.any { it.email.equals(currentEmail, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Text("Seguridad y acceso", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = if (biometricsEnabled) MotorLogOrange else MotorLogTextSecondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Acceso biométrico", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                    Text(
                        text = if (currentEmail.isBlank()) "Inicia sesión para gestionar huella"
                        else "Vinculada a $currentEmail",
                        fontSize = 11.sp,
                        color = MotorLogTextSecondary
                    )
                }
                Switch(
                    checked = biometricsEnabled,
                    enabled = currentEmail.isNotBlank(),
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            sessionManager.registerBiometricAccount(
                                email = currentEmail,
                                fullName = userName?.takeIf { it.isNotBlank() } ?: currentEmail
                            )
                        } else {
                            sessionManager.removeBiometricAccount(currentEmail)
                        }
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = MotorLogOrange)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        ProfileMenuItem(
            icon = Icons.Default.LockReset,
            title = "Cambiar contraseña"
        ) {
            navController.navigate(Screen.ForgotPassword.route)
        }

        ProfileMenuItem(
            icon = Icons.Default.PhonelinkLock,
            title = "Sesiones y dispositivo actual"
        ) {
            navController.navigate(Screen.SesionesActivas.route)
        }
    }
}