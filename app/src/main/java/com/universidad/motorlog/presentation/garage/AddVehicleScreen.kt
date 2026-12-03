package com.universidad.motorlog.presentation.garage

import android.net.Uri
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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.TwoWheeler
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
import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.presentation.components.VehiclePhotoPicker
import com.universidad.motorlog.ui.theme.*

@Composable
fun AddVehicleScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var vehicleType by remember { mutableStateOf("Carro") }
    val apiType = if (vehicleType == "Carro") "car" else "motorcycle"

    var selectedMake by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("") }
    var mileage by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val makes by garageViewModel.makes.collectAsState()
    val models by garageViewModel.models.collectAsState()
    val years by garageViewModel.years.collectAsState()
    val isLoadingCatalog by garageViewModel.catalogLoading.collectAsState()
    val catalogError by garageViewModel.catalogError.collectAsState()
    val serverError by garageViewModel.actionError.collectAsState()

    LaunchedEffect(apiType) {
        selectedMake = ""
        selectedModel = ""
        selectedYear = ""
        validationError = null
        garageViewModel.clearActionError()
        garageViewModel.loadCatalogMakes(apiType)
    }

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
            Text("NUEVO VEHÍCULO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Registrar vehículo", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Text("Selecciona los datos desde tu catálogo oficial.", fontSize = 12.sp, color = MotorLogTextSecondary)

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val options = listOf(
                "Carro" to Icons.Default.DirectionsCar,
                "Moto" to Icons.Default.TwoWheeler
            )
            options.forEach { (label, icon) ->
                val selected = vehicleType == label
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clickable { vehicleType = label },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MotorLogOrange else MotorLogSurface,
                    border = BorderStroke(1.dp, if (selected) MotorLogOrange else MotorLogBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) MotorLogSurface else MotorLogTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (selected) MotorLogSurface else MotorLogTextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        VehiclePhotoPicker(
            photoUri = photoUri,
            onPhotoSelected = { photoUri = it },
            label = "Foto del vehículo (opcional)"
        )

        if (isLoadingCatalog) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                color = MotorLogOrange
            )
        }

        if (catalogError != null) {
            Text(
                text = catalogError!!,
                color = MotorLogError,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }

        CatalogDropdownField(
            label = "Marca",
            selectedValue = selectedMake,
            placeholder = if (makes.isEmpty()) "Cargando marcas..." else "Selecciona una marca",
            options = makes,
            enabled = makes.isNotEmpty(),
            onOptionSelected = { make ->
                selectedMake = make
                selectedModel = ""
                selectedYear = ""
                validationError = null
                garageViewModel.loadCatalogModels(apiType, make)
            }
        )

        CatalogDropdownField(
            label = "Modelo",
            selectedValue = selectedModel,
            placeholder = if (selectedMake.isBlank()) "Primero elige una marca" else "Selecciona un modelo",
            options = models,
            enabled = models.isNotEmpty(),
            onOptionSelected = { model ->
                selectedModel = model
                selectedYear = ""
                validationError = null
                garageViewModel.loadCatalogYears(apiType, selectedMake, model)
            }
        )

        val yearStrings = years.map { it.toString() }
        CatalogDropdownField(
            label = "Año",
            selectedValue = selectedYear,
            placeholder = if (yearStrings.isEmpty()) "Primero elige un modelo" else "Selecciona el año",
            options = yearStrings,
            enabled = yearStrings.isNotEmpty(),
            onOptionSelected = { yr ->
                selectedYear = yr
                validationError = null
            }
        )

        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text("Kilometraje actual (km)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = mileage,
                onValueChange = { input ->
                    mileage = input.filter { it.isDigit() }
                    validationError = null
                },
                placeholder = { Text("Ej. 18500", fontSize = 12.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )
        }

        val activeError = validationError ?: serverError
        if (activeError != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(activeError, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val parsedYear = selectedYear.toIntOrNull()
                val parsedMileage = mileage.toIntOrNull()

                when {
                    selectedMake.isBlank() || selectedModel.isBlank() -> {
                        validationError = "Selecciona marca y modelo del catálogo"
                        return@Button
                    }
                    parsedYear == null -> {
                        validationError = "Selecciona el año del vehículo"
                        return@Button
                    }
                    mileage.isBlank() || parsedMileage == null || parsedMileage < 0 -> {
                        validationError = "Ingresa un kilometraje válido (solo números positivos)"
                        return@Button
                    }
                }

                validationError = null
                garageViewModel.addVehicle(
                    request = VehicleRequest(
                        type = apiType,
                        make = selectedMake,
                        model = selectedModel,
                        year = parsedYear,
                        mileage = parsedMileage
                    ),
                    photoUri = photoUri,
                    context = context,
                    onSuccess = {
                        navController.popBackStack()
                    }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Guardar en mi garaje", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogDropdownField(
    label: String,
    selectedValue: String,
    placeholder: String,
    options: List<String>,
    enabled: Boolean,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                placeholder = { Text(placeholder, fontSize = 12.sp) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface,
                    disabledContainerColor = MotorLogSurface.copy(alpha = 0.6f)
                )
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 13.sp) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}