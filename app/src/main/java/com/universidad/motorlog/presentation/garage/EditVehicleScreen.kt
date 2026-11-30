package com.universidad.motorlog.presentation.garage

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.data.remote.MotorLogApiService
import com.universidad.motorlog.ui.theme.MotorLogOrange
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

@Composable
fun EditVehicleScreen(
    navController: NavController,
    garageViewModel: GarageViewModel,
    vehicleId: Long = 0L,
    baseServerUrl: String = "http://localhost:8080",
    apiService: MotorLogApiService? = null,
    onSaved: () -> Unit = { navController.popBackStack() }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var type by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var mileage by remember { mutableStateOf("") }
    var currentPhotoUrl by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(vehicleId) {
        val response = apiService?.getVehicleById(vehicleId)
        if (response?.isSuccessful == true) {
            response.body()?.let { v ->
                type = v.type ?: ""
                make = v.make
                model = v.model
                year = v.year.toString()
                mileage = v.mileage.toString()
                currentPhotoUrl = v.photoUrl
            }
        }
        isLoading = false
    }

    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MotorLogOrange)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Editar Vehículo", style = MaterialTheme.typography.headlineSmall)

        val imageModel: Any? = selectedImageUri ?: currentPhotoUrl?.let { "$baseServerUrl$it" }
        if (imageModel != null) {
            AsyncImage(
                model = imageModel,
                contentDescription = "$make $model",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }

        OutlinedButton(
            onClick = { imagePicker.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (imageModel == null) "Seleccionar foto" else "Cambiar foto")
        }

        OutlinedTextField(
            value = type,
            onValueChange = { type = it },
            label = { Text("Tipo (ej. Auto, Moto)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = make,
            onValueChange = { make = it },
            label = { Text("Marca") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Modelo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = year,
            onValueChange = { year = it },
            label = { Text("Año") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = mileage,
            onValueChange = { mileage = it },
            label = { Text("Kilometraje") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    val request = VehicleRequest(
                        type = type,
                        make = make,
                        model = model,
                        year = year.toIntOrNull() ?: 2020,
                        mileage = mileage.toIntOrNull() ?: 0
                    )
                    val res = apiService?.updateVehicle(vehicleId, request)
                    if (res?.isSuccessful == true) {
                        selectedImageUri?.let { uri ->
                            val part = uriToMultipart(context, uri)
                            apiService.uploadVehiclePhoto(vehicleId, part)
                        }
                        onSaved()
                    }
                    isLoading = false
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Guardar cambios")
        }
    }
}

private fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part {
    val inputStream = context.contentResolver.openInputStream(uri)!!
    val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
    tempFile.outputStream().use { inputStream.copyTo(it) }
    val requestBody = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData("file", tempFile.name, requestBody)
}