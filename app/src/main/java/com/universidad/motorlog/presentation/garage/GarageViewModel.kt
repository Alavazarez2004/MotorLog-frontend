package com.universidad.motorlog.presentation.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universidad.motorlog.data.model.VehicleRequest
import com.universidad.motorlog.data.model.VehicleResponse
import com.universidad.motorlog.data.repository.VehicleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GarageUiState {
    object Loading : GarageUiState()
    data class Success(val vehicles: List<VehicleResponse>) : GarageUiState()
    data class Error(val message: String) : GarageUiState()
}

class GarageViewModel(private val repository: VehicleRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<GarageUiState>(GarageUiState.Loading)
    val uiState: StateFlow<GarageUiState> = _uiState.asStateFlow()

    private val _selectedVehicle = MutableStateFlow<VehicleResponse?>(null)
    val selectedVehicle: StateFlow<VehicleResponse?> = _selectedVehicle.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    // Estados de tu catálogo propio (Marca -> Modelo -> Año)
    private val _makes = MutableStateFlow<List<String>>(emptyList())
    val makes: StateFlow<List<String>> = _makes.asStateFlow()

    private val _models = MutableStateFlow<List<String>>(emptyList())
    val models: StateFlow<List<String>> = _models.asStateFlow()

    private val _years = MutableStateFlow<List<Int>>(emptyList())
    val years: StateFlow<List<Int>> = _years.asStateFlow()

    private val _catalogLoading = MutableStateFlow(false)
    val catalogLoading: StateFlow<Boolean> = _catalogLoading.asStateFlow()

    private val _catalogError = MutableStateFlow<String?>(null)
    val catalogError: StateFlow<String?> = _catalogError.asStateFlow()

    fun clearActionError() {
        _actionError.value = null
    }

    fun selectVehicle(vehicle: VehicleResponse) {
        _selectedVehicle.value = vehicle
    }

    fun loadVehicles() {
        viewModelScope.launch {
            _uiState.value = GarageUiState.Loading
            repository.getVehicles()
                .onSuccess { _uiState.value = GarageUiState.Success(it) }
                .onFailure { _uiState.value = GarageUiState.Error(it.message ?: "Error al cargar vehículos") }
        }
    }

    fun addVehicle(request: VehicleRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            repository.createVehicle(request)
                .onSuccess {
                    loadVehicles()
                    onSuccess()
                }
                .onFailure { _actionError.value = it.message }
        }
    }

    fun updateVehicle(id: Long, request: VehicleRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            repository.updateVehicle(id, request)
                .onSuccess { updated ->
                    _selectedVehicle.value = updated
                    loadVehicles()
                    onSuccess()
                }
                .onFailure { _actionError.value = it.message }
        }
    }

    fun deleteVehicle(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _actionError.value = null
            repository.deleteVehicle(id)
                .onSuccess {
                    _selectedVehicle.value = null
                    loadVehicles()
                    onSuccess()
                }
                .onFailure { _actionError.value = it.message }
        }
    }

    fun loadCatalogMakes(apiType: String) {
        viewModelScope.launch {
            _catalogLoading.value = true
            _catalogError.value = null
            _makes.value = emptyList()
            _models.value = emptyList()
            _years.value = emptyList()

            repository.getCatalogMakes(apiType)
                .onSuccess { _makes.value = it }
                .onFailure { _catalogError.value = it.message }
            _catalogLoading.value = false
        }
    }

    fun loadCatalogModels(apiType: String, make: String) {
        viewModelScope.launch {
            _catalogLoading.value = true
            _catalogError.value = null
            _models.value = emptyList()
            _years.value = emptyList()

            repository.getCatalogModels(apiType, make)
                .onSuccess { _models.value = it }
                .onFailure { _catalogError.value = it.message }
            _catalogLoading.value = false
        }
    }

    fun loadCatalogYears(apiType: String, make: String, model: String) {
        viewModelScope.launch {
            _catalogLoading.value = true
            _catalogError.value = null
            _years.value = emptyList()

            repository.getCatalogYears(apiType, make, model)
                .onSuccess { _years.value = it }
                .onFailure { _catalogError.value = it.message }
            _catalogLoading.value = false
        }
    }
}