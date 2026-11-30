package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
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

@Composable
fun PerfilAjustesScreen(
    navController: NavController,
    sessionManager: SessionManager
) {
    val userName by sessionManager.userNameFlow.collectAsState(initial = "Usuario")
    val userEmail by sessionManager.userEmailFlow.collectAsState(initial = "")
    val coroutineScope = rememberCoroutineScope()

    val displayName = userName?.takeIf { it.isNotBlank() } ?: "Usuario MotorLog"
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "ML" }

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
                        if (!userEmail.isNullOrBlank()) {
                            Text(userEmail!!, fontSize = 12.sp, color = MotorLogTextSecondary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ProfileMenuItem(Icons.Default.Person, "Datos personales") {}
            ProfileMenuItem(Icons.Default.Lock, "Seguridad y acceso") { navController.navigate(Screen.SeguridadAcceso.route) }
            ProfileMenuItem(Icons.Default.Shield, "Privacidad del historial") {}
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