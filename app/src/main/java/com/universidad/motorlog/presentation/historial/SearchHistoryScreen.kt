package com.universidad.motorlog.presentation.historial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.ui.theme.*

@Composable
fun HistorialSearchScreen(navController: NavController) {
    var query by remember { mutableStateOf("Centro") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("MotorLog", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Encuentra ese detalle.", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Text("Busca piezas, referencias o proveedores en toda tu bitácora.", fontSize = 12.sp, color = MotorLogTextSecondary)

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = { IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, contentDescription = "Limpiar") } },
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
        )

        Spacer(modifier = Modifier.height(20.dp))

        SearchResultCard("Luces auxiliares de doble color", "Yamaha MT-07 · 18,450 km", "Motoeléctrica Centro")
        Spacer(modifier = Modifier.height(12.dp))
        SearchResultCard("Cambio de pastillas de cerámica", "JAC Frison T8 · 42,100 km", "Refacciones Centro")
        Spacer(modifier = Modifier.height(12.dp))
        SearchResultCard("Nueva placa de soporte reloj", "Yamaha MT-07 · 15,200 km", "Refacciones Centro")
    }
}

@Composable
fun SearchResultCard(title: String, vehicle: String, provider: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MotorLogSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(vehicle, fontSize = 11.sp, color = MotorLogTextSecondary)
            Text(provider, fontSize = 11.sp, color = MotorLogOrange)
        }
    }
}