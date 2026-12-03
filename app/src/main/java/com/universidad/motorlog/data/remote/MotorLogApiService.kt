package com.universidad.motorlog.data.remote

import com.universidad.motorlog.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

data class MessageResponse(
    val message: String
)

data class UserProfileResponse(
    val id: Long? = null,
    val fullName: String? = null,
    val nombre: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val telefono: String? = null
)

data class SessionRegisterRequest(
    val deviceId: String,
    val deviceName: String,
    val osVersion: String
)

data class SessionResponse(
    val id: Long,
    val deviceId: String,
    val deviceName: String,
    val osVersion: String? = null,
    val lastActiveAt: String? = null,
    val currentDevice: Boolean = false
)

interface MotorLogApiService {

    // --- AUTENTICACIÓN ---
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>
    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body body: Map<String, String>): Response<MessageResponse>
    @POST("api/auth/reset-password")
    suspend fun resetPassword(@Body body: Map<String, String>): Response<MessageResponse>

    // --- USUARIO / CUENTA ---
    @GET("api/users/me")
    suspend fun getMyProfile(): Response<UserProfileResponse>

    // --- VEHÍCULOS DEL USUARIO ---
    @GET("api/vehicles")
    suspend fun getVehicles(): Response<List<VehicleResponse>>

    @GET("api/vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: Long): Response<VehicleResponse>

    @POST("api/vehicles")
    suspend fun createVehicle(@Body request: VehicleRequest): Response<VehicleResponse>

    @PUT("api/vehicles/{id}")
    suspend fun updateVehicle(
        @Path("id") id: Long,
        @Body request: VehicleRequest
    ): Response<VehicleResponse>

    @Multipart
    @POST("api/vehicles/{id}/photo")
    suspend fun uploadVehiclePhoto(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part
    ): Response<VehicleResponse>

    @DELETE("api/vehicles/{id}")
    suspend fun deleteVehicle(@Path("id") id: Long): Response<Unit>

    // --- CATÁLOGO PROPIO ---
    @GET("catalog/{type}/makes")
    suspend fun getCatalogMakes(
        @Path("type") type: String,
        @Query("q") query: String = ""
    ): Response<List<String>>

    @GET("catalog/{type}/makes/{make}/models")
    suspend fun getCatalogModels(
        @Path("type") type: String,
        @Path("make") make: String,
        @Query("q") query: String = ""
    ): Response<List<String>>

    @GET("catalog/{type}/makes/{make}/models/{model}/years")
    suspend fun getCatalogYears(
        @Path("type") type: String,
        @Path("make") make: String,
        @Path("model") model: String
    ): Response<List<Int>>

    // --- BITÁCORA / INTERVENCIONES ---
    @GET("api/vehicles/{vehicleId}/logs")
    suspend fun getVehicleLogs(@Path("vehicleId") vehicleId: Long): Response<List<MaintenanceLogResponse>>

    @POST("api/vehicles/{vehicleId}/logs")
    suspend fun createVehicleLog(
        @Path("vehicleId") vehicleId: Long,
        @Body request: MaintenanceLogRequest
    ): Response<MaintenanceLogResponse>

    @PUT("api/logs/{logId}")
    suspend fun updateLog(
        @Path("logId") logId: Long,
        @Body request: MaintenanceLogRequest
    ): Response<MaintenanceLogResponse>

    @Multipart
    @POST("api/logs/{logId}/evidences")
    suspend fun uploadLogEvidence(
        @Path("logId") logId: Long,
        @Part file: MultipartBody.Part
    ): Response<MaintenanceLogResponse>

    @DELETE("api/logs/{logId}")
    suspend fun deleteLog(@Path("logId") logId: Long): Response<Unit>

    // --- TRANSFERENCIAS DE VEHICULOS ---
    @POST("api/vehicles/{id}/transfer/request")
    suspend fun requestTransfer(
        @Path("id") id: Long,
        @Body body: Map<String, String>
    ): Response<TransferResponse>

    @GET("api/vehicles/transfers/incoming")
    suspend fun getIncomingTransfers(): Response<List<TransferResponse>>

    @GET("api/vehicles/transfers/outgoing")
    suspend fun getOutgoingTransfers(): Response<List<TransferResponse>>

    @POST("api/vehicles/transfers/{transferId}/accept")
    suspend fun acceptTransfer(
        @Path("transferId") transferId: Long,
        @Body body: Map<String, String>
    ): Response<MessageResponse>

    @DELETE("api/vehicles/transfers/{transferId}")
    suspend fun cancelTransfer(@Path("transferId") transferId: Long): Response<Unit>

    @POST("api/sessions/register")
    suspend fun registerSession(@Body request: SessionRegisterRequest): Response<SessionResponse>

    @GET("api/sessions")
    suspend fun getActiveSessions(
        @Query("currentDeviceId") currentDeviceId: String
    ): Response<List<SessionResponse>>

    @DELETE("api/sessions/{sessionId}")
    suspend fun revokeSession(@Path("sessionId") sessionId: Long): Response<Unit>
}