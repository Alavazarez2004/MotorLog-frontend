package com.universidad.motorlog.presentation.garage

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*
import com.universidad.motorlog.data.remote.ApiConfig
@Composable
fun EditVehicleScreen(
    navController: NavController,
    garageViewModel: GarageViewModel
) {
    val context = LocalContext.current
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val current = vehicle

    if (current == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("No hay vehículo seleccionado para editar", color = MotorLogTextSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
                ) {
                    Text("Regresar")
                }
            }
        }
        return
    }

    val initialIsMoto = current.type?.contains("moto", ignoreCase = true) == true
    var vehicleType by remember(current.id) { mutableStateOf(if (initialIsMoto) "Moto" else "Carro") }
    val apiType = if (vehicleType == "Carro") "car" else "motorcycle"

    var selectedMake by remember(current.id) { mutableStateOf(current.make) }
    var selectedModel by remember(current.id) { mutableStateOf(current.model) }
    var selectedYear by remember(current.id) { mutableStateOf(current.year.toString()) }
    var mileage by remember(current.id) { mutableStateOf(current.mileage.toString()) }
    var selectedImageUri by remember(current.id) { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val makes by garageViewModel.makes.collectAsState()
    val models by garageViewModel.models.collectAsState()
    val years by garageViewModel.years.collectAsState()
    val isLoadingCatalog by garageViewModel.catalogLoading.collectAsState()
    val serverError by garageViewModel.actionError.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) selectedImageUri = uri
    }

    LaunchedEffect(current.id) {
        garageViewModel.clearActionError()
        garageViewModel.loadCatalogMakes(apiType)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar vehículo", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que deseas eliminar ${current.make} ${current.model} y su historial?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        garageViewModel.deleteVehicle(current.id) {
                            navController.popBackStack(Screen.Garage.route, inclusive = false)
                        }
                    }
                ) {
                    Text("Eliminar", color = MotorLogError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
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
            Text("EDITAR VEHÍCULO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MotorLogError)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Editar ${current.make} ${current.model}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        // Vista previa de foto actual o nueva seleccionada
        val serverBase = ApiConfig.BASE_URL.trimEnd('/')
        val existingUrl = current.photoUrl?.takeIf { it.isNotBlank() }?.let { url ->
            if (url.startsWith("http")) url else "$serverBase$url"
        }
        val imageModel: Any? = selectedImageUri ?: existingUrl

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clickable { imagePicker.launch("image/*") },
            shape = RoundedCornerShape(12.dp),
            color = MotorLogSurface,
            border = BorderStroke(1.dp, MotorLogBorder)
        ) {
            if (imageModel != null) {
                AsyncImage(
                    model = imageModel,
                    contentDescription = "${current.make} ${current.model}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Toca para agregar fotografía", fontSize = 12.sp, color = MotorLogTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = { imagePicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(if (imageModel == null) "Seleccionar foto" else "Cambiar foto", color = MotorLogTextPrimary)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selector Carro / Moto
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
                        .height(48.dp)
                        .clickable {
                            if (vehicleType != label) {
                                vehicleType = label
                                selectedMake = ""
                                selectedModel = ""
                                selectedYear = ""
                                validationError = null
                                garageViewModel.loadCatalogMakes(if (label == "Carro") "car" else "motorcycle")
                            }
                        },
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
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) MotorLogSurface else MotorLogTextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (isLoadingCatalog) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                color = MotorLogOrange
            )
        }

        CatalogDropdownField(
            label = "Marca",
            selectedValue = selectedMake,
            placeholder = "Selecciona una marca",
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
            placeholder = "Selecciona un modelo",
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
            placeholder = "Selecciona el año",
            options = yearStrings,
            enabled = yearStrings.isNotEmpty(),
            onOptionSelected = { yr ->
                selectedYear = yr
                validationError = null
            }
        )

        Column(modifier = Modifier.padding(bottom = 12.dp)) {
            Text(
                text = "Kilometraje actual (mínimo ${current.mileage} km)",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MotorLogTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = mileage,
                onValueChange = { input ->
                    mileage = input.filter { it.isDigit() }
                    validationError = null
                },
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
            Spacer(modifier = Modifier.height(6.dp))
            Text(activeError, color = MotorLogError, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val parsedYear = selectedYear.toIntOrNull()
                val parsedMileage = mileage.toIntOrNull()

                when {
                    selectedMake.isBlank() || selectedModel.isBlank() -> {
                        validationError = "Selecciona marca y modelo"
                        return@Button
                    }
                    parsedYear == null -> {
                        validationError = "Selecciona el año del vehículo"
                        return@Button
                    }
                    parsedMileage == null || parsedMileage < current.mileage -> {
                        validationError = "El kilometraje no puede ser menor al registrado (${current.mileage} km)"
                        return@Button
                    }
                }

                validationError = null
                garageViewModel.updateVehicle(
                    id = current.id,
                    request = VehicleRequest(
                        type = apiType,
                        make = selectedMake,
                        model = selectedModel,
                        year = parsedYear,
                        mileage = parsedMileage
                    ),
                    photoUri = selectedImageUri,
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
            Text("Guardar cambios", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}