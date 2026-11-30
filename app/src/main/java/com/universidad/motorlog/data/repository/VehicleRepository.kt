package com.universidad.motorlog.data.repository

import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.data.model.VehicleResponse
import com.universidad.motorlog.data.remote.MotorLogApiService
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
}