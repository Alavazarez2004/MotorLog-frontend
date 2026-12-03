package com.universidad.motorlog.data

import android.content.Context
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.data.remote.RetrofitClient
import com.universidad.motorlog.data.repository.AuthRepository
import com.universidad.motorlog.data.repository.MaintenanceRepository
import com.universidad.motorlog.data.repository.VehicleRepository

class AppContainer(context: Context) {
    val sessionManager = SessionManager(context.applicationContext)
    val apiService = RetrofitClient.createApiService(sessionManager)

    val authRepository = AuthRepository(apiService, sessionManager)
    val vehicleRepository = VehicleRepository(apiService)
    val maintenanceRepository = MaintenanceRepository(apiService)
}