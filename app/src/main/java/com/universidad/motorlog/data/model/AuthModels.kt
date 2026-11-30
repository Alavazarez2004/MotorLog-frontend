package com.universidad.motorlog.data.model

// --- AUTH ---
data class AuthRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val fullName: String? = null,
    val email: String? = null
)

// --- VEHÍCULOS ---
data class VehicleRequest(
    val type: String,
    val make: String,
    val model: String,
    val year: Int,
    val mileage: Int
)

data class VehicleResponse(
    val id: Long,
    val type: String? = null,
    val make: String,
    val model: String,
    val year: Int,
    val mileage: Int = 0,
    val photoUrl: String? = null
)

// --- BITÁCORA / INTERVENCIONES ---
data class MaintenanceLogRequest(
    val vehicleId: Long,
    val category: String,
    val title: String,
    val date: String,
    val mileage: Int,
    val notes: String? = null,
    val referenceCode: String? = null,
    val compatibility: String? = null,
    val provider: String? = null,
    val cost: Double? = null
)

data class MaintenanceLogResponse(
    val id: Long,
    val vehicleId: Long,
    val category: String,
    val title: String,
    val date: String,
    val mileage: Int,
    val notes: String? = null,
    val referenceCode: String? = null,
    val compatibility: String? = null,
    val provider: String? = null,
    val cost: Double? = null
)