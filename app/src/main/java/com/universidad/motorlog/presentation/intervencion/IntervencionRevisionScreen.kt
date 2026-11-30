package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionRevisionScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }

            Text("Todo listo para registrar.", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            StepperHeader(currentStep = 4)
            Spacer(modifier = Modifier.height(16.dp))

            // Resumen Datos Básicos
            SummaryBlock("DATOS BÁSICOS", listOf("Fecha" to "24 oct 2026", "Kilometraje" to "18,450 km"))
            Spacer(modifier = Modifier.height(12.dp))
            SummaryBlock("DETALLES TÉCNICOS", listOf("Referencia" to "LED-DC-02", "Proveedor" to "Motoeléctrica Centro", "Coste" to "$1,680.00 MXN"))
        }

        Button(
            onClick = { navController.navigate(Screen.IntervencionDetalle.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Guardar intervención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SummaryBlock(title: String, items: List<Pair<String, String>>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MotorLogSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, fontSize = 12.sp, color = MotorLogTextSecondary)
                    Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}