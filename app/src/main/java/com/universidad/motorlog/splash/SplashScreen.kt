package com.universidad.motorlog.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController) {
    // Simula 2.5 segundos de carga antes de ir a WelcomeScreen
    LaunchedEffect(key1 = true) {
        delay(2500L)
        navController.navigate(Screen.Welcome.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Encabezado principal
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "MotorLog",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "TU GARAJE, AL DÍA",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogOrange,
                letterSpacing = 2.sp
            )
        }

        // Pistón animado subiendo y bajando
        PistonLoadingAnimation(
            message = "Iniciando sistema..."
        )

        // Pie de pantalla
        Text(
            text = "v1.0.0 · MotorLog Mobile",
            fontSize = 11.sp,
            color = MotorLogTextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )
    }
}