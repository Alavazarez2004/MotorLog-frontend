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
            val response = api.login(AuthRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(
                    token = body.token,
                    fullName = body.fullName ?: email.substringBefore("@"),
                    email = body.email ?: email
                )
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
            val response = api.register(RegisterRequest(fullName = name, email = email, password = password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(
                    token = body.token,
                    fullName = body.fullName ?: body.fullName ?: name,
                    email = body.email ?: email
                )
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