package com.universidad.motorlog.presentation.acceso

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*
import com.universidad.motorlog.util.BiometricAuthHelper
import kotlinx.coroutines.launch

@Composable
fun BiometricsScreen(
    navController: NavController,
    sessionManager: SessionManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("MotorLog", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("SEGURIDAD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
                color = MotorLogOrange.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Huella digital",
                        tint = MotorLogOrange,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Entra con tu huella",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Activa el acceso biométrico para abrir tu garaje en segundos sin escribir tu contraseña cada vez.",
                fontSize = 13.sp,
                color = MotorLogTextSecondary,
                textAlign = TextAlign.Center
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage!!,
                    color = MotorLogError,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    errorMessage = null
                    BiometricAuthHelper.authenticate(
                        context = context,
                        title = "Activar huella en MotorLog",
                        subtitle = "Coloca tu dedo en el sensor para vincular tu acceso",
                        negativeButtonText = "Cancelar",
                        onSuccess = {
                            scope.launch {
                                sessionManager.bindBiometricsToCurrentUser()
                                navController.navigate(Screen.Garage.route) {
                                    popUpTo(Screen.Welcome.route) { inclusive = true }
                                }
                            }
                        },
                        onError = { errorMessage = it }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Activar acceso biométrico", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    sessionManager.clearPendingBiometricCredentials()
                    navController.navigate(Screen.Garage.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MotorLogBorder)
            ) {
                Text("Ahora no", fontSize = 14.sp, color = MotorLogTextPrimary)
            }
        }
    }
}