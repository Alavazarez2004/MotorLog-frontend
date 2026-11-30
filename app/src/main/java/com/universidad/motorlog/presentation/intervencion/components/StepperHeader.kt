package com.universidad.motorlog.presentation.intervencion.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.universidad.motorlog.ui.theme.MotorLogOrange
import com.universidad.motorlog.ui.theme.MotorLogTextSecondary

@Composable
fun StepperHeader(currentStep: Int) {
    val steps = listOf("1. Datos", "2. Detalles", "3. Evidencias", "4. Revisión")

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("PASO $currentStep DE 4", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            steps.forEachIndexed { index, title ->
                val stepNum = index + 1
                val isActive = stepNum <= currentStep
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                color = if (isActive) MotorLogOrange else Color.LightGray,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        fontSize = 9.sp,
                        fontWeight = if (stepNum == currentStep) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) MotorLogOrange else MotorLogTextSecondary
                    )
                }
            }
        }
    }
}