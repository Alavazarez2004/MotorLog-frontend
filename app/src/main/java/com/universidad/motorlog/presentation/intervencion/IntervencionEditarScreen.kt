package com.universidad.motorlog.presentation.intervencion

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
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
import com.universidad.motorlog.data.model.MaintenanceLogRequest
import com.universidad.motorlog.data.remote.ApiConfig
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.presentation.garage.GarageViewModel
import com.universidad.motorlog.ui.theme.*
import java.util.Calendar
import java.util.Locale

@Composable
fun InterventionEditorScreen(
    navController: NavController,
    garageViewModel: GarageViewModel,
    maintenanceViewModel: MaintenanceViewModel
) {
    val context = LocalContext.current
    val log by maintenanceViewModel.selectedLog.collectAsState()
    val vehicle by garageViewModel.selectedVehicle.collectAsState()
    val isSaving by maintenanceViewModel.isSaving.collectAsState()
    val error by maintenanceViewModel.actionError.collectAsState()

    val current = log ?: return
    val vehicleId = vehicle?.id ?: current.vehicleId

    var categoryUi by remember(current.id) {
        mutableStateOf(MaintenanceViewModel.categoryApiToUi(current.category))
    }
    var title by remember(current.id) { mutableStateOf(current.title) }
    var date by remember(current.id) { mutableStateOf(current.date) }
    var mileage by remember(current.id) { mutableStateOf(current.mileage.toString()) }
    var notes by remember(current.id) { mutableStateOf(current.description.orEmpty()) }
    var reference by remember(current.id) { mutableStateOf(current.partNumbers.orEmpty()) }
    var compatibility by remember(current.id) { mutableStateOf(current.compatibility.orEmpty()) }
    var provider by remember(current.id) { mutableStateOf(current.provider.orEmpty()) }
    var mechanicName by remember(current.id) { mutableStateOf(current.mechanicName.orEmpty()) }
    var mechanicRating by remember(current.id) { mutableStateOf(current.mechanicRating) }
    var cost by remember(current.id) { mutableStateOf(current.cost?.toString().orEmpty()) }
    var keptUrls by remember(current.id) { mutableStateOf(current.evidenceUrls) }
    var newUris by remember(current.id) { mutableStateOf<List<Uri>>(emptyList()) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) newUris = newUris + uris
    }

    val cal = Calendar.getInstance()
    val datePicker = remember {
        DatePickerDialog(
            context,
            { _, y, m, d -> date = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d) },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar intervención", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que deseas eliminar \"${current.title}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    maintenanceViewModel.deleteLog(current.id, vehicleId) {
                        navController.popBackStack(Screen.Bitacora.route, inclusive = false)
                    }
                }) {
                    Text("Eliminar", color = MotorLogError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (isSaving) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            PistonLoadingAnimation(message = "Actualizando registro...")
        }
        return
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
            Text(
                "EDITAR REGISTRO",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogTextSecondary
            )
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MotorLogError)
            }
        }

        Text(
            "Editar intervención",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextPrimary
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Preventiva", "Correctiva", "Modificación").forEach { option ->
                val selected = categoryUi == option
                Surface(
                    onClick = { categoryUi = option },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) MotorLogOrange else MotorLogSurface,
                    border = BorderStroke(1.dp, if (selected) MotorLogOrange else MotorLogBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = option,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MotorLogSurface else MotorLogTextPrimary,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        InterventionTextField("Título", title) { title = it }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Fecha", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = date,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { datePicker.show() }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MotorLogSurface,
                        unfocusedContainerColor = MotorLogSurface
                    )
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                InterventionTextField("Kilometraje - km", mileage) { input ->
                    mileage = input.filter { it.isDigit() }
                }
            }
        }

        InterventionTextField("Notas del usuario", notes, maxLines = 4) { notes = it }
        InterventionTextField("Referencia / número de parte", reference) { reference = it }
        InterventionTextField("Compatibilidad", compatibility) { compatibility = it }
        InterventionTextField("Proveedor", provider) { provider = it }
        InterventionTextField("Mecánico o técnico (mano de obra)", mechanicName) { mechanicName = it }

        Text(
            "CALIFICACIÓN DEL TRABAJO (1 A 5 ESTRELLAS)",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (star in 1..5) {
                val filled = (mechanicRating ?: 0) >= star
                IconButton(
                    onClick = { mechanicRating = if (mechanicRating == star) null else star },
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
                text = mechanicRating?.let { "$it / 5" } ?: "Sin calificar",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MotorLogTextSecondary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        InterventionTextField("Coste total (MXN)", cost) { input ->
            cost = input.filter { it.isDigit() || it == '.' }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "EVIDENCIAS (${keptUrls.size + newUris.size})",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        val serverBase = ApiConfig.BASE_URL.trimEnd('/')
        keptUrls.forEach { relUrl ->
            val full = if (relUrl.startsWith("http")) relUrl else "$serverBase$relUrl"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = full,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Evidencia guardada", fontSize = 12.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { keptUrls = keptUrls.filterNot { it == relUrl } }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Quitar",
                        tint = MotorLogError
                    )
                }
            }
        }

        newUris.forEachIndexed { idx, uri ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Nueva foto #${idx + 1}", fontSize = 12.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = { newUris = newUris.filterIndexed { i, _ -> i != idx } }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Quitar",
                        tint = MotorLogError
                    )
                }
            }
        }

        OutlinedButton(
            onClick = { galleryPicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                Icons.Default.AddPhotoAlternate,
                contentDescription = null,
                tint = MotorLogOrange
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Agregar más fotos", color = MotorLogTextPrimary)
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(error!!, color = MotorLogError, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val parsedMileage = mileage.toIntOrNull() ?: current.mileage
                val req = MaintenanceLogRequest(
                    category = MaintenanceViewModel.categoryUiToApi(categoryUi),
                    title = title.trim(),
                    mileage = parsedMileage,
                    description = notes.trim().ifBlank { null },
                    partNumbers = reference.trim().ifBlank { null },
                    compatibility = compatibility.trim().ifBlank { null },
                    provider = provider.trim().ifBlank { null },
                    mechanicName = mechanicName.trim().ifBlank { null },
                    mechanicRating = mechanicRating,
                    cost = cost.toDoubleOrNull(),
                    date = date,
                    keepEvidenceUrls = keptUrls
                )
                maintenanceViewModel.updateExistingLog(
                    logId = current.id,
                    vehicleId = vehicleId,
                    request = req,
                    newEvidenceUris = newUris,
                    context = context,
                    onSuccess = {
                        vehicle?.let { v ->
                            if (parsedMileage > v.mileage) {
                                garageViewModel.selectVehicle(v.copy(mileage = parsedMileage))
                                garageViewModel.loadVehicles()
                            }
                        }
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
            Text("Guardar cambios", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InterventionTextField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    maxLines: Int = 1,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            maxLines = maxLines,
            keyboardOptions = KeyboardOptions.Default,
            shape = RoundedCornerShape(10.dp),
            trailingIcon = if (icon != null) { { Icon(icon, contentDescription = null, tint = MotorLogTextSecondary) } } else null,
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = MotorLogSurface, unfocusedContainerColor = MotorLogSurface)
        )
    }
}