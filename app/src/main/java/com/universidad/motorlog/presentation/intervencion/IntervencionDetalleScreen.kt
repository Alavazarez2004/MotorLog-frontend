package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionDetalleScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
        }

        Text("Luces auxiliares de doble color", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))

        // Banner Éxito
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MotorLogSuccessBg
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MotorLogSuccess)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Intervención guardada", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MotorLogSuccess)
                    Text("Ya forma parte de tu bitácora privada", fontSize = 10.sp, color = MotorLogSuccess)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Miniatura Evidencia Clickeable
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.IntervencionVisor.route) },
            shape = RoundedCornerShape(10.dp),
            color = MotorLogSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp).background(MotorLogBorder, RoundedCornerShape(8.dp)))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Montaje de luces auxiliares", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = { navController.navigate(Screen.IntervencionEditar.route) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Editar intervención", color = MotorLogTextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}