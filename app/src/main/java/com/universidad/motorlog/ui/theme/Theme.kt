package com.universidad.motorlog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MotorLogOrange,
    onPrimary = Color.White,
    secondary = MotorLogTextPrimary,
    onSecondary = Color.White,
    background = MotorLogBackground,
    onBackground = MotorLogTextPrimary,
    surface = MotorLogSurface,
    onSurface = MotorLogTextPrimary,
    onSurfaceVariant = MotorLogTextSecondary,
    outline = MotorLogBorder,
    error = MotorLogError,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = MotorLogOrange,
    onPrimary = Color.White,
    secondary = MotorLogSurface,
    onSecondary = MotorLogTextPrimary,
    background = Color(0xFF121417),
    onBackground = Color.White,
    surface = Color(0xFF191C1E),
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFF9EA4AB),
    outline = Color(0xFF2C3136),
    error = MotorLogError,
    onError = Color.White
)

@Composable
fun MotorLogTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}