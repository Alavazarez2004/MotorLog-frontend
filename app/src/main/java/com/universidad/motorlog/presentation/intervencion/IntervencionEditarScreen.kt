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
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.ui.theme.*

@Composable
fun InterventionEditorScreen(navController: NavController) {
    var category by remember { mutableStateOf("Modificación eléctrica") }
    var title by remember { mutableStateOf("Luces auxiliares de doble color") }
    var date by remember { mutableStateOf("24 oct 2026") }
    var mileage by remember { mutableStateOf("18,450") }
    var notes by remember { mutableStateOf("Luces LED blancas / ámbar. Registré el montaje del par de luces y un interruptor de 3 posiciones. Etiquetas anotadas: blanco, ámbar y común. Añadí foto del soporte y boceto de cables y polos para revisión.") }
    var reference by remember { mutableStateOf("LED-DC-02") }
    var compatibility by remember { mutableStateOf("MT-07 2022 · por verificar") }
    var provider by remember { mutableStateOf("Motoeléctrica Centro") }
    var cost by remember { mutableStateOf("$1,680.00 MXN") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Text("REGISTRO EXISTENTE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Editar intervención", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)

        Spacer(modifier = Modifier.height(16.dp))

        // Badge Vehículo
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).background(Color.LightGray, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = Color.DarkGray)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Yamaha MT-07", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("2022 · 689 cc", fontSize = 11.sp, color = MotorLogTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        InterventionTextField("Categoría", category) { category = it }
        InterventionTextField("Título", title) { title = it }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                InterventionTextField("Fecha", date, icon = Icons.Default.CalendarToday) { date = it }
            }
            Column(modifier = Modifier.weight(1f)) {
                InterventionTextField("Kilometraje - km", mileage) { mileage = it }
            }
        }

        InterventionTextField("Notas del usuario · B / I / Lista", notes, maxLines = 4) { notes = it }
        InterventionTextField("Referencia anotada", reference) { reference = it }
        InterventionTextField("Compatibilidad", compatibility) { compatibility = it }
        InterventionTextField("Proveedor", provider) { provider = it }
        InterventionTextField("Coste total · opcional", cost) { cost = it }

        Spacer(modifier = Modifier.height(12.dp))

        Text("EVIDENCIAS · 2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
        Text("montaje-led.jpg · boceto-cables.jpg", fontSize = 11.sp, color = MotorLogTextPrimary)
        Text("Gestionar evidencias", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MotorLogOrange, modifier = Modifier.clickable { })

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MotorLogError.copy(alpha = 0.05f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("¿Eliminar esta intervención?", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MotorLogError)
                Text("Se borrarán este registro y sus 2 evidencias. La ficha de Yamaha MT-07 y sus otros registros se conservarán.", fontSize = 11.sp, color = MotorLogTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MotorLogSurface, contentColor = MotorLogTextPrimary)
                ) {
                    Text("Conservar intervención", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InterventionTextField(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, maxLines: Int = 1, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            maxLines = maxLines,
            shape = RoundedCornerShape(10.dp),
            trailingIcon = if (icon != null) { { Icon(icon, contentDescription = null, tint = MotorLogTextSecondary) } } else null,
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
        )
    }
}