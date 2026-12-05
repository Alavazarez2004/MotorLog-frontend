package com.universidad.motorlog.presentation.intervencion

import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionDetallesScreen(
    navController: NavController,
    maintenanceViewModel: MaintenanceViewModel
) {
    val draft by maintenanceViewModel.draft.collectAsState()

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

            Text("Lo que hiciste, en detalle.", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            StepperHeader(currentStep = 2)
            Spacer(modifier = Modifier.height(16.dp))

            Text("NOTAS DEL USUARIO (OPCIONAL)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = draft.notes,
                onValueChange = { v -> maintenanceViewModel.updateDraft { it.copy(notes = v) } },
                placeholder = { Text("Describe piezas cambiadas, observaciones o ajustes realizados...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MotorLogOrange.copy(alpha = 0.08f)
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Todos los campos de esta pantalla son opcionales.", fontSize = 11.sp, color = MotorLogOrange)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FormField("Número de parte / referencia", draft.partNumbers, "Ej. FIL-204") { v ->
                maintenanceViewModel.updateDraft { it.copy(partNumbers = v) }
            }
            FormField("Compatibilidad", draft.compatibility, "Ej. Modelo original / genérico") { v ->
                maintenanceViewModel.updateDraft { it.copy(compatibility = v) }
            }
            FormField("Proveedor o taller", draft.provider, "Ej. Refaccionaria Centro") { v ->
                maintenanceViewModel.updateDraft { it.copy(provider = v) }
            }
            FormField("Coste total (MXN)", draft.cost, "Ej. 850.00", KeyboardType.Decimal) { v ->
                val filtered = v.filter { it.isDigit() || it == '.' }
                maintenanceViewModel.updateDraft { it.copy(cost = filtered) }
            }

            Spacer(modifier = Modifier.height(4.dp))
            FormField("Mecánico o técnico (mano de obra)", draft.mechanicName, "Ej. Don Luis / Mecánica López") { v ->
                maintenanceViewModel.updateDraft { it.copy(mechanicName = v) }
            }

            Text("CALIFICACIÓN DEL TRABAJO (1 A 5 ESTRELLAS)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            StarRatingSelector(
                rating = draft.mechanicRating,
                onRatingSelected = { newRating ->
                    maintenanceViewModel.updateDraft { it.copy(mechanicRating = newRating) }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        Button(
            onClick = { navController.navigate(Screen.IntervencionEvidencias.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 12.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Continuar a evidencias", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MotorLogTextPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { if (placeholder.isNotBlank()) Text(placeholder, fontSize = 12.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MotorLogSurface,
                unfocusedContainerColor = MotorLogSurface
            )
        )
    }
}
@Composable
fun StarRatingSelector(
    rating: Int?,
    onRatingSelected: (Int?) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (star in 1..5) {
            val filled = (rating ?: 0) >= star
            IconButton(
                onClick = {
                    onRatingSelected(if (rating == star) null else star)
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "$star estrellas",
                    tint = if (filled) MotorLogOrange else MotorLogTextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = rating?.let { "$it / 5" } ?: "Sin calificar",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MotorLogTextSecondary
        )
    }
}