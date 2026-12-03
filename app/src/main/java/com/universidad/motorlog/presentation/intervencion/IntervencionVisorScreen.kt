package com.universidad.motorlog.presentation.intervencion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.universidad.motorlog.ui.theme.*
import com.universidad.motorlog.data.remote.ApiConfig
@Composable
fun IntervencionVisorScreen(
    navController: NavController,
    maintenanceViewModel: MaintenanceViewModel
) {
    val log by maintenanceViewModel.selectedLog.collectAsState()
    val startIndex by maintenanceViewModel.selectedEvidenceIndex.collectAsState()
    val urls = log?.evidenceUrls.orEmpty()

    if (urls.isEmpty()) {
        navController.popBackStack()
        return
    }

    var currentIndex by remember(startIndex) { mutableIntStateOf(startIndex.coerceIn(0, urls.lastIndex)) }
    val serverBase = ApiConfig.BASE_URL.trimEnd('/')
    val fullUrl = urls[currentIndex].let { if (it.startsWith("http")) it else "$serverBase$it" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "EVIDENCIA · ${currentIndex + 1} DE ${urls.size}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MotorLogTextSecondary
                )
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar")
                }
            }

            Text(log?.title ?: "Evidencia", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            AsyncImage(
                model = fullUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MotorLogSurface)
            )

            if (urls.size > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex-- },
                        enabled = currentIndex > 0
                    ) { Text("Anterior") }
                    OutlinedButton(
                        onClick = { if (currentIndex < urls.lastIndex) currentIndex++ },
                        enabled = currentIndex < urls.lastIndex
                    ) { Text("Siguiente") }
                }
            }
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Volver a la intervención", color = MotorLogTextPrimary, fontWeight = FontWeight.Bold)
        }
    }
}