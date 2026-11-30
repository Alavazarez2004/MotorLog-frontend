package com.universidad.motorlog.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.universidad.motorlog.R
import com.universidad.motorlog.ui.theme.MotorLogTextSecondary

@Composable
fun PistonLoadingAnimation(
    modifier: Modifier = Modifier,
    message: String = "Cargando..."
) {
    // Configuración del bucle de animación infinita
    val infiniteTransition = rememberInfiniteTransition(label = "pistonLoop")

    // Animación de traslación vertical Y (Sube y Baja)
    val translateY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -35f, // Distancia en pixeles que sube el pistón
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse // Al llegar arriba, se regresa hacia abajo
        ),
        label = "pistonMovement"
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Pistón animado
        Image(
            painter = painterResource(id = R.drawable.loading_piston),
            contentDescription = "Pistón en movimiento",
            modifier = Modifier
                .size(70.dp)
                .graphicsLayer {
                    translationY = translateY // Aplica el movimiento vertical
                }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextSecondary
        )
    }
}