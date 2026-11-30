package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionEvidenciasScreen(navController: NavController) {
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

            Text("Que no falte evidencia.", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Fotos, bocetos o capturas del manual.", fontSize = 12.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(12.dp))
            StepperHeader(currentStep = 3)
            Spacer(modifier = Modifier.height(16.dp))

            // Botones de carga
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MediaUploadButton("Cámara", Icons.Default.CameraAlt, Modifier.weight(1f))
                MediaUploadButton("Galería", Icons.Default.Image, Modifier.weight(1f))
                MediaUploadButton("Documento", Icons.Default.Description, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Archivo 1 Exitoso
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MotorLogSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(MotorLogBorder, RoundedCornerShape(6.dp)))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("montaje-led.jpg", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("2.4 MB · Fotografía", fontSize = 10.sp, color = MotorLogTextSecondary)
                    }
                    IconButton(onClick = {}) { Icon(Icons.Default.Delete, contentDescription = null, tint = MotorLogTextSecondary) }
                }
            }
        }

        Button(
            onClick = { navController.navigate(Screen.IntervencionRevision.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 12.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Continuar a revisión", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MediaUploadButton(text: String, icon: ImageVector, modifier: Modifier) {
    OutlinedButton(
        onClick = {},
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(20.dp))
            Text(text, fontSize = 10.sp, color = MotorLogTextPrimary)
        }
    }
}