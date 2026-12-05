package com.universidad.motorlog.presentation.cuenta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.data.remote.MotorLogApiService
import com.universidad.motorlog.data.remote.SessionRegisterRequest
import com.universidad.motorlog.data.remote.SessionResponse
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SesionesActivasScreen(
    navController: NavController,
    sessionManager: SessionManager,
    apiService: MotorLogApiService
) {
    val userEmail by sessionManager.userEmailFlow.collectAsState(initial = "")
    val coroutineScope = rememberCoroutineScope()

    val currentDeviceId = remember { sessionManager.getOrCreateDeviceId() }
    val fallbackDeviceName = remember { sessionManager.getDeviceModelLabel() }
    val fallbackOsVersion = remember { sessionManager.getOsVersionLabel() }

    var sessions by remember { mutableStateOf<List<SessionResponse>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(currentDeviceId) {
        isLoading = true
        statusMessage = null
        try {
            apiService.registerSession(
                SessionRegisterRequest(
                    deviceId = currentDeviceId,
                    deviceName = fallbackDeviceName,
                    osVersion = fallbackOsVersion
                )
            )
            val response = apiService.getActiveSessions(currentDeviceId)
            if (response.isSuccessful && response.body() != null) {
                sessions = response.body()!!
            } else {
                sessions = listOf(
                    SessionResponse(
                        id = 0L,
                        deviceId = currentDeviceId,
                        deviceName = fallbackDeviceName,
                        osVersion = fallbackOsVersion,
                        currentDevice = true
                    )
                )
                statusMessage = "Mostrando sesión local del equipo actual."
            }
        } catch (_: Exception) {
            sessions = listOf(
                SessionResponse(
                    id = 0L,
                    deviceId = currentDeviceId,
                    deviceName = fallbackDeviceName,
                    osVersion = fallbackOsVersion,
                    currentDevice = true
                )
            )
            statusMessage = "Sin conexión al servidor; se muestra el dispositivo actual."
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text("Tus dispositivos", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!userEmail.isNullOrBlank()) {
                Text(
                    text = "Cuenta: $userEmail",
                    fontSize = 12.sp,
                    color = MotorLogTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MotorLogOrange)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(sessions, key = { "${it.id}_${it.deviceId}" }) { item ->
                        val subtitle = buildString {
                            if (item.currentDevice) append("SESIÓN ACTUAL · ")
                            append(item.osVersion ?: fallbackOsVersion)
                            item.lastActiveAt?.take(16)?.replace("T", " ")?.let {
                                append(" · Última actividad: $it")
                            }
                        }
                        SessionDeviceItem(
                            device = item.deviceName,
                            status = subtitle,
                            isCurrent = item.currentDevice
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusMessage
                    ?: "Cada teléfono con sesión iniciada en tu cuenta aparece listado aquí para control de acceso.",
                fontSize = 11.sp,
                color = MotorLogTextSecondary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                coroutineScope.launch {
                    sessionManager.clearSession()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogError)
        ) {
            Text("Cerrar sesión en este dispositivo", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SessionDeviceItem(device: String, status: String, isCurrent: Boolean) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = MotorLogSurface) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Smartphone,
                contentDescription = null,
                tint = if (isCurrent) MotorLogOrange else MotorLogTextSecondary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(device, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                Text(status, fontSize = 10.sp, color = MotorLogTextSecondary)
            }
        }
    }
}