package com.universidad.motorlog.presentation.acceso

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universidad.motorlog.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val nameRegex = Regex("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$")
    private val emailRegex = Regex("^[a-zA-Z0-9]+(?:\\.[a-zA-Z0-9]+)*@[a-zA-Z0-9]+(?:\\.[a-zA-Z0-9]+)+$")

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Completa correo y contraseña")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.login(email.trim(), password)
                .onSuccess { _uiState.value = AuthUiState.Success }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "Error al iniciar sesión") }
        }
    }

    fun register(name: String, email: String, password: String) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        when {
            cleanName.isBlank() -> {
                _uiState.value = AuthUiState.Error("El nombre es obligatorio")
                return
            }
            !nameRegex.matches(cleanName) -> {
                _uiState.value = AuthUiState.Error("El nombre no acepta números ni símbolos")
                return
            }
            cleanEmail.isBlank() -> {
                _uiState.value = AuthUiState.Error("El correo electrónico es obligatorio")
                return
            }
            !emailRegex.matches(cleanEmail) -> {
                _uiState.value = AuthUiState.Error("El correo solo permite letras, números, '@' y '.'")
                return
            }
            password.length < 6 -> {
                _uiState.value = AuthUiState.Error("La contraseña debe tener mínimo 6 caracteres")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            repository.register(cleanName, cleanEmail, password)
                .onSuccess { _uiState.value = AuthUiState.Success }
                .onFailure { _uiState.value = AuthUiState.Error(it.message ?: "Error en el registro") }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}