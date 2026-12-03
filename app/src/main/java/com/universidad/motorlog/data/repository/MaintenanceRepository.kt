package com.universidad.motorlog.data.repository

import android.content.Context
import android.net.Uri
import com.universidad.motorlog.data.model.MaintenanceLogRequest
import com.universidad.motorlog.data.model.MaintenanceLogResponse
import com.universidad.motorlog.data.remote.MotorLogApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response

class MaintenanceRepository(private val api: MotorLogApiService) {

    private fun parseError(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                JSONObject(raw).optString("message").takeIf { it.isNotBlank() } ?: fallback
            } else fallback
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getLogsByVehicle(vehicleId: Long): Result<List<MaintenanceLogResponse>> = try {
        val res = api.getVehicleLogs(vehicleId)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseError(res, "Error al cargar la bitácora (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
    }

    suspend fun createLog(vehicleId: Long, request: MaintenanceLogRequest): Result<MaintenanceLogResponse> = try {
        val res = api.createVehicleLog(vehicleId, request)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseError(res, "No se pudo guardar la intervención (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
    }

    suspend fun updateLog(logId: Long, request: MaintenanceLogRequest): Result<MaintenanceLogResponse> = try {
        val res = api.updateLog(logId, request)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseError(res, "No se pudo actualizar la intervención (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
    }

    suspend fun uploadEvidence(context: Context, logId: Long, uri: Uri): Result<MaintenanceLogResponse> = try {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return Result.failure(Exception("No se pudo leer el archivo seleccionado"))
        val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
        val ext = if (mimeType.contains("png")) "png" else "jpg"
        val reqBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", "evidencia_${logId}_${System.currentTimeMillis()}.$ext", reqBody)

        val res = api.uploadLogEvidence(logId, part)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseError(res, "No se pudo subir evidencia (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error al subir evidencia: ${e.localizedMessage}"))
    }

    suspend fun deleteLog(logId: Long): Result<Unit> = try {
        val res = api.deleteLog(logId)
        if (res.isSuccessful) Result.success(Unit)
        else Result.failure(Exception(parseError(res, "No se pudo eliminar el registro (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de conexión: ${e.localizedMessage}"))
    }
}