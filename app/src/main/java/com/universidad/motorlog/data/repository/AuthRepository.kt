package com.universidad.motorlog.data.repository

import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.data.model.AuthRequest
import com.universidad.motorlog.data.model.AuthResponse
import com.universidad.motorlog.data.model.RegisterRequest
import com.universidad.motorlog.data.remote.MotorLogApiService

class AuthRepository(
    private val api: MotorLogApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val response = api.login(AuthRequest(cleanEmail, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val resolvedName = body.fullName ?: cleanEmail.substringBefore("@")
                val resolvedEmail = body.email ?: cleanEmail
                sessionManager.saveSession(
                    token = body.token,
                    fullName = resolvedName,
                    email = resolvedEmail
                )
                try {
                    api.registerSession(
                        com.universidad.motorlog.data.remote.SessionRegisterRequest(
                            deviceId = sessionManager.getOrCreateDeviceId(),
                            deviceName = sessionManager.getDeviceModelLabel(),
                            osVersion = sessionManager.getOsVersionLabel()
                        )
                    )
                } catch (_: Exception) {
                    // Si falla el registro inmediato de sesión, SesionesActivasScreen lo reintentará al abrir
                }
                sessionManager.setPendingBiometricCredentials(resolvedEmail, resolvedName, password)
                Result.success(body)
            } else {
                Result.failure(Exception("Credenciales incorrectas (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión con el servidor: ${e.localizedMessage}"))
        }
    }

    suspend fun register(name: String, email: String, password: String): Result<AuthResponse> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val cleanName = name.trim()
            val response = api.register(RegisterRequest(fullName = cleanName, email = cleanEmail, password = password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val resolvedName = body.fullName ?: cleanName
                val resolvedEmail = body.email ?: cleanEmail
                sessionManager.saveSession(
                    token = body.token,
                    fullName = resolvedName,
                    email = resolvedEmail
                )
                sessionManager.setPendingBiometricCredentials(resolvedEmail, resolvedName, password)
                Result.success(body)
            } else {
                Result.failure(Exception("Error al registrar cuenta (${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión con el servidor: ${e.localizedMessage}"))
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    suspend fun hasActiveSession(): Boolean {
        return !sessionManager.getToken().isNullOrBlank()
    }
}