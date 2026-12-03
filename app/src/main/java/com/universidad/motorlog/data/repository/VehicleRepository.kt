package com.universidad.motorlog.data.repository

import android.content.Context
import android.net.Uri
import com.universidad.motorlog.data.model.TransferResponse
import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.data.model.VehicleResponse
import com.universidad.motorlog.data.remote.MotorLogApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response

class VehicleRepository(private val api: MotorLogApiService) {

    private fun parseErrorMessage(response: Response<*>, fallback: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (!raw.isNullOrBlank()) {
                JSONObject(raw).optString("message").takeIf { it.isNotBlank() } ?: fallback
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun getVehicles(): Result<List<VehicleResponse>> = try {
        val response = api.getVehicles()
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception(parseErrorMessage(response, "Error al cargar vehículos (${response.code()})")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun createVehicle(request: VehicleRequest): Result<VehicleResponse> = try {
        val response = api.createVehicle(request)
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception(parseErrorMessage(response, "No se pudo guardar el vehículo (${response.code()})")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun updateVehicle(id: Long, request: VehicleRequest): Result<VehicleResponse> = try {
        val response = api.updateVehicle(id, request)
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception(parseErrorMessage(response, "No se pudo actualizar el vehículo (${response.code()})")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun uploadVehiclePhoto(context: Context, vehicleId: Long, photoUri: Uri): Result<VehicleResponse> = try {
        val bytes = context.contentResolver.openInputStream(photoUri)?.use { it.readBytes() }
            ?: return Result.failure(Exception("No se pudo leer la imagen seleccionada"))

        val mimeType = context.contentResolver.getType(photoUri) ?: "image/jpeg"
        val extension = if (mimeType.contains("png")) "png" else "jpg"
        val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", "vehicle_$vehicleId.$extension", requestBody)

        val response = api.uploadVehiclePhoto(vehicleId, part)
        if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!)
        } else {
            Result.failure(Exception(parseErrorMessage(response, "No se pudo subir la foto (${response.code()})")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Error al subir foto: ${e.localizedMessage}"))
    }

    suspend fun deleteVehicle(id: Long): Result<Unit> = try {
        val response = api.deleteVehicle(id)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception(parseErrorMessage(response, "No se pudo eliminar el vehículo (${response.code()})")))
        }
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun getCatalogMakes(type: String, query: String = ""): Result<List<String>> = try {
        val res = api.getCatalogMakes(type, query)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseErrorMessage(res, "Error al cargar marcas (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun getCatalogModels(type: String, make: String, query: String = ""): Result<List<String>> = try {
        val res = api.getCatalogModels(type, make, query)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseErrorMessage(res, "Error al cargar modelos (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun getCatalogYears(type: String, make: String, model: String): Result<List<Int>> = try {
        val res = api.getCatalogYears(type, make, model)
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseErrorMessage(res, "Error al cargar años (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun requestTransfer(id: Long, targetEmail: String): Result<TransferResponse> = try {
        val res = api.requestTransfer(id, mapOf("email" to targetEmail.trim()))
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception(parseErrorMessage(res, "No se pudo iniciar la transferencia (${res.code()})")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun getIncomingTransfers(): Result<List<TransferResponse>> = try {
        val res = api.getIncomingTransfers()
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception("Error al consultar solicitudes"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getOutgoingTransfers(): Result<List<TransferResponse>> = try {
        val res = api.getOutgoingTransfers()
        if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
        else Result.failure(Exception("Error al consultar transferencias enviadas"))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun acceptTransfer(transferId: Long, code: String): Result<String> = try {
        val res = api.acceptTransfer(transferId, mapOf("code" to code.trim()))
        if (res.isSuccessful) Result.success(res.body()?.message ?: "Vehículo recibido")
        else Result.failure(Exception(parseErrorMessage(res, "Código inválido o expirado")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }

    suspend fun cancelTransfer(transferId: Long): Result<Unit> = try {
        val res = api.cancelTransfer(transferId)
        if (res.isSuccessful) Result.success(Unit)
        else Result.failure(Exception(parseErrorMessage(res, "No se pudo cancelar")))
    } catch (e: Exception) {
        Result.failure(Exception("Error de red: ${e.localizedMessage}"))
    }
}