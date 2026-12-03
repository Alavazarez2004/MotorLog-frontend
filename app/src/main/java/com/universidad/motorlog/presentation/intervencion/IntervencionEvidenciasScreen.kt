package com.universidad.motorlog.presentation.intervencion

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.intervencion.components.StepperHeader
import com.universidad.motorlog.ui.theme.*
import java.io.File

@Composable
fun IntervencionEvidenciasScreen(
    navController: NavController,
    maintenanceViewModel: MaintenanceViewModel
) {
    val context = LocalContext.current
    val draft by maintenanceViewModel.draft.collectAsState()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            maintenanceViewModel.updateDraft { it.copy(evidenceUris = it.evidenceUris + uris) }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val file = File(context.cacheDir, "cam_evidencia_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            val uri = Uri.fromFile(file)
            maintenanceViewModel.updateDraft { it.copy(evidenceUris = it.evidenceUris + uri) }
        }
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
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }

            Text("Evidencias fotográficas", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Opcional · Fotos del trabajo, refacciones o tickets.", fontSize = 12.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(12.dp))
            StepperHeader(currentStep = 3)
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MediaUploadButton(
                    text = "Cámara",
                    icon = Icons.Default.CameraAlt,
                    modifier = Modifier.weight(1f),
                    onClick = { cameraLauncher.launch(null) }
                )
                MediaUploadButton(
                    text = "Galería",
                    icon = Icons.Default.Image,
                    modifier = Modifier.weight(1f),
                    onClick = { galleryLauncher.launch("image/*") }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (draft.evidenceUris.isEmpty()) {
                Text(
                    text = "Aún no has adjuntado fotos. Puedes continuar sin evidencias o agregar desde cámara/galería.",
                    fontSize = 12.sp,
                    color = MotorLogTextSecondary
                )
            } else {
                draft.evidenceUris.forEachIndexed { index, uri ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MotorLogSurface,
                        border = BorderStroke(1.dp, MotorLogBorder)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Evidencia #${index + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Lista para subir al servidor", fontSize = 10.sp, color = MotorLogTextSecondary)
                            }
                            IconButton(onClick = {
                                maintenanceViewModel.updateDraft { d ->
                                    d.copy(evidenceUris = d.evidenceUris.filterIndexed { i, _ -> i != index })
                                }
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Quitar", tint = MotorLogError)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = { navController.navigate(Screen.IntervencionRevision.route) },
            modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 12.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
        ) {
            Text("Continuar a revisión", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MediaUploadButton(text: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MotorLogOrange, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text, fontSize = 11.sp, color = MotorLogTextPrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}