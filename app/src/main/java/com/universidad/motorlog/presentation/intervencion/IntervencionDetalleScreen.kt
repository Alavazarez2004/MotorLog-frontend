package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.data.remote.ApiConfig
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.ui.theme.*

@Composable
fun IntervencionDetalleScreen(
    navController: NavController,
    maintenanceViewModel: MaintenanceViewModel
) {
    val log by maintenanceViewModel.selectedLog.collectAsState()
    val justCreated by maintenanceViewModel.justCreated.collectAsState()
    val current = log ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
        }

        Text(
            text = MaintenanceViewModel.categoryApiToUi(current.category).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogOrange
        )
        Text(
            current.title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MotorLogTextPrimary
        )
        Text(
            "${current.date} · ${current.mileage} km",
            fontSize = 12.sp,
            color = MotorLogTextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (justCreated) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MotorLogSuccessBg
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MotorLogSuccess
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Intervención guardada",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MotorLogSuccess
                        )
                        Text(
                            "Ya forma parte de tu bitácora privada",
                            fontSize = 10.sp,
                            color = MotorLogSuccess
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        SummaryBlock(
            title = "DETALLES DEL SERVICIO",
            items = listOf(
                "Referencia" to (current.partNumbers?.takeIf { it.isNotBlank() }
                    ?: "No registrada"),
                "Compatibilidad" to (current.compatibility?.takeIf { it.isNotBlank() }
                    ?: "No registrada"),
                "Proveedor" to (current.provider?.takeIf { it.isNotBlank() }
                    ?: "Registro personal"),
                "Coste total" to (current.cost?.let { "$${"%.2f".format(it)} MXN" }
                    ?: "No registrado")
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Mano de obra / Mecánico y calificación con estrellas
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MotorLogSurface,
            border = BorderStroke(1.dp, MotorLogBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    "MANO DE OBRA Y CALIFICACIÓN",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MotorLogTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mecánico / técnico", fontSize = 12.sp, color = MotorLogTextSecondary)
                    Text(
                        text = current.mechanicName?.takeIf { it.isNotBlank() } ?: "No especificado",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MotorLogTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Calificación", fontSize = 12.sp, color = MotorLogTextSecondary)
                    val rating = current.mechanicRating
                    if (rating != null && rating in 1..5) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            for (star in 1..5) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = null,
                                    tint = if (star <= rating) MotorLogOrange else MotorLogTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "$rating / 5",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MotorLogTextPrimary
                            )
                        }
                    } else {
                        Text(
                            "Sin calificar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MotorLogTextSecondary
                        )
                    }
                }
            }
        }

        if (!current.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MotorLogSurface,
                border = BorderStroke(1.dp, MotorLogBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "NOTAS DEL USUARIO",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MotorLogTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(current.description, fontSize = 13.sp, color = MotorLogTextPrimary)
                }
            }
        }

        if (current.evidenceUrls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "EVIDENCIAS (${current.evidenceUrls.size})",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogTextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            val serverBase = ApiConfig.BASE_URL.trimEnd('/')
            current.evidenceUrls.forEachIndexed { index, relUrl ->
                val fullUrl = if (relUrl.startsWith("http")) relUrl else "$serverBase$relUrl"
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable {
                            maintenanceViewModel.selectEvidenceIndex(index)
                            navController.navigate(Screen.IntervencionVisor.route)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = MotorLogSurface,
                    border = BorderStroke(1.dp, MotorLogBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        AsyncImage(
                            model = fullUrl,
                            contentDescription = "Evidencia ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Evidencia #${index + 1} · Toca para ampliar",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { navController.navigate(Screen.IntervencionEditar.route) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                "Editar intervención",
                color = MotorLogTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}