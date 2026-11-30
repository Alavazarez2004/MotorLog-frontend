package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionDatosScreen(navController: NavController) {
    var selectedType by remember { mutableStateOf("Modificación") }
    var title by remember { mutableStateOf("Luces auxiliares de doble color") }
    var date by remember { mutableStateOf("24 oct 2026") }
    var mileage by remember { mutableStateOf("18,450") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Nueva intervención", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(12.dp))

            StepperHeader(currentStep = 1)
            Spacer(modifier = Modifier.height(20.dp))

            Text("TIPO DE INTERVENCIÓN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))

            OptionCard("Preventiva", "Mantenimiento programado", selectedType == "Preventiva") { selectedType = "Preventiva" }
            Spacer(modifier = Modifier.height(8.dp))
            OptionCard("Correctiva", "Reparación de una falla", selectedType == "Correctiva") { selectedType = "Correctiva" }
            Spacer(modifier = Modifier.height(8.dp))
            OptionCard("Modificación", "Cambios eléctricos o mecánicos", selectedType == "Modificación") { selectedType = "Modificación" }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Título del registro", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Fecha", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        trailingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kilometraje - km", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = mileage,
                        onValueChange = { mileage = it },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
                    )
                }
            }
        }

        Button(
            onClick = { navController.navigate(Screen.IntervencionDetalles.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Continuar a detalles", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun OptionCard(title: String, subtitle: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MotorLogOrange.copy(alpha = 0.08f) else MotorLogSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) MotorLogOrange else MotorLogBorder)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = MotorLogOrange))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 11.sp, color = MotorLogTextSecondary)
            }
        }
    }
}