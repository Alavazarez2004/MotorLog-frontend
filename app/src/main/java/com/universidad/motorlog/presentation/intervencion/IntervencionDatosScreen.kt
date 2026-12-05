package com.universidad.motorlog.presentation.intervencion

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*
import java.util.Calendar
import java.util.Locale

@Composable
fun IntervencionDatosScreen(
    navController: NavController,
    maintenanceViewModel: MaintenanceViewModel
) {
    val context = LocalContext.current
    val draft by maintenanceViewModel.draft.collectAsState()
    var validationError by remember { mutableStateOf<String?>(null) }

    val calendar = Calendar.getInstance()
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                maintenanceViewModel.updateDraft { it.copy(date = formatted) }
                validationError = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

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

            OptionCard("Preventiva", "Mantenimiento programado", draft.categoryUi == "Preventiva") {
                maintenanceViewModel.updateDraft { it.copy(categoryUi = "Preventiva") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OptionCard("Correctiva", "Reparación de una falla", draft.categoryUi == "Correctiva") {
                maintenanceViewModel.updateDraft { it.copy(categoryUi = "Correctiva") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OptionCard("Modificación", "Cambios eléctricos o mecánicos", draft.categoryUi == "Modificación") {
                maintenanceViewModel.updateDraft { it.copy(categoryUi = "Modificación") }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text("Título del registro", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = draft.title,
                onValueChange = { value ->
                    maintenanceViewModel.updateDraft { it.copy(title = value) }
                    validationError = null
                },
                placeholder = { Text("Ej. Cambio de aceite y filtro", fontSize = 12.sp) },
                singleLine = true,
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
                        value = draft.date,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Elegir fecha")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Kilometraje - km", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = draft.mileage,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }
                            maintenanceViewModel.updateDraft { it.copy(mileage = clean) }
                            validationError = null
                        },
                        placeholder = { Text("Ej. 18500", fontSize = 12.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
                    )
                }
            }

            if (validationError != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(validationError!!, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        Button(
            onClick = {
                when {
                    draft.title.isBlank() -> validationError = "Ingresa un título para la intervención"
                    draft.mileage.isBlank() -> validationError = "Ingresa el kilometraje del servicio"
                    else -> navController.navigate(Screen.IntervencionDetalles.route)
                }
            },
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
        border = BorderStroke(1.dp, if (isSelected) MotorLogOrange else MotorLogBorder)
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