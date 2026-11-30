package com.universidad.motorlog.presentation.bitacora

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun BitacoraScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todas") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 80.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text("YAMAHA MT-07", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            }

            Text("Bitácora", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(12.dp))

            // Tarjeta vehículo cabecera
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEEEEE)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.Gray, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Yamaha MT-07", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("2022 · 689 cc", fontSize = 11.sp, color = MotorLogTextSecondary)
                    }
                    Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = MotorLogTextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Buscador
            Text("Buscar en este vehículo", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Pieza, referencia o proveedor", fontSize = 12.sp) },
                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Chips de Filtro
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChipItem("Todas - 3", selectedFilter == "Todas") { selectedFilter = "Todas" }
                FilterChipItem("Preventiva", selectedFilter == "Preventiva") { selectedFilter = "Preventiva" }
                FilterChipItem("Correctiva", selectedFilter == "Correctiva") { selectedFilter = "Correctiva" }
                FilterChipItem("Modif.", selectedFilter == "Modif.") { selectedFilter = "Modif." }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("2026 · MÁS RECIENTE PRIMERO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(12.dp))

            // Cronología Items
            TimelineCard(
                category = "Modificación",
                title = "Luces auxiliares de doble color",
                dateInfo = "24 OCT 2026 · 18,458 km",
                details = "2 evidencias · Motoeléctrica Centro",
                icon = Icons.Default.FlashOn,
                badgeBg = MotorLogOrange.copy(alpha = 0.15f),
                badgeTextColor = MotorLogOrange,
                onClick = { navController.navigate(Screen.IntervencionDetalle.route) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            TimelineCard(
                category = "Preventiva",
                title = "Cambio de aceite y filtro",
                dateInfo = "12 SEP 2026 · 18,000 km",
                details = "1 evidencia · Servicio registrado",
                icon = Icons.Default.Build,
                badgeBg = Color(0xFFE8EAEF),
                badgeTextColor = MotorLogTextSecondary,
                onClick = { navController.navigate(Screen.IntervencionDetalle.route) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            TimelineCard(
                category = "Preventiva",
                title = "Limpieza y ajuste de cadena",
                dateInfo = "20 AGO 2026 · 17,200 km",
                details = "1 evidencia · Notas de revisión",
                icon = Icons.Default.Build,
                badgeBg = Color(0xFFE8EAEF),
                badgeTextColor = MotorLogTextSecondary,
                onClick = { navController.navigate(Screen.IntervencionDetalle.route) }
            )
        }

        // Botón inferior fijo
        Button(
            onClick = { navController.navigate(Screen.IntervencionDatos.route) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp)
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Añadir intervención", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FilterChipItem(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MotorLogOrange.copy(alpha = 0.15f) else Color(0xFFEEEEEE)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MotorLogOrange else MotorLogTextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TimelineCard(
    category: String,
    title: String,
    dateInfo: String,
    details: String,
    icon: ImageVector,
    badgeBg: Color,
    badgeTextColor: Color,
    onClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { onClick() }) {
        Icon(icon, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(24.dp).padding(top = 4.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MotorLogBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                        Text(category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = badgeTextColor, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MotorLogTextSecondary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(dateInfo, fontSize = 10.sp, color = MotorLogTextSecondary)
                Text(details, fontSize = 10.sp, color = MotorLogTextSecondary)
            }
        }
    }
}