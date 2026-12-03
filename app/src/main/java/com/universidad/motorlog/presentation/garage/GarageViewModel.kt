package com.universidad.motorlog.presentation.garage

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universidad.motorlog.data.model.TransferResponse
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

    private val _incomingTransfers = MutableStateFlow<List<TransferResponse>>(emptyList())
    val incomingTransfers: StateFlow<List<TransferResponse>> = _incomingTransfers.asStateFlow()

    private val _activeTransfer = MutableStateFlow<TransferResponse?>(null)
    val activeTransfer: StateFlow<TransferResponse?> = _activeTransfer.asStateFlow()

    private val _isTransferLoading = MutableStateFlow(false)
    val isTransferLoading: StateFlow<Boolean> = _isTransferLoading.asStateFlow()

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

    fun addVehicle(
        request: VehicleRequest,
        photoUri: Uri? = null,
        context: Context? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _actionError.value = null
            repository.createVehicle(request)
                .onSuccess { created ->
                    if (photoUri != null && context != null) {
                        repository.uploadVehiclePhoto(context, created.id, photoUri)
                            .onFailure { _actionError.value = it.message }
                    }
                    loadVehicles()
                    onSuccess()
                }
                .onFailure { _actionError.value = it.message }
        }
    }

    fun updateVehicle(
        id: Long,
        request: VehicleRequest,
        photoUri: Uri? = null,
        context: Context? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _actionError.value = null
            repository.updateVehicle(id, request)
                .onSuccess { updated ->
                    var finalVehicle = updated
                    if (photoUri != null && context != null) {
                        repository.uploadVehiclePhoto(context, id, photoUri)
                            .onSuccess { withPhoto -> finalVehicle = withPhoto }
                            .onFailure { _actionError.value = it.message }
                    }
                    _selectedVehicle.value = finalVehicle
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

    fun selectTransfer(transfer: TransferResponse) {
        _actionError.value = null
        _activeTransfer.value = transfer
    }

    fun loadPendingTransfers() {
        viewModelScope.launch {
            repository.getIncomingTransfers().onSuccess { _incomingTransfers.value = it }
            repository.getOutgoingTransfers().onSuccess { list ->
                if (_activeTransfer.value == null && list.isNotEmpty()) {
                    _activeTransfer.value = list.first()
                }
            }
        }
    }

    fun requestVehicleTransfer(vehicleId: Long, targetEmail: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isTransferLoading.value = true
            _actionError.value = null
            repository.requestTransfer(vehicleId, targetEmail)
                .onSuccess { transfer ->
                    _activeTransfer.value = transfer
                    _isTransferLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isTransferLoading.value = false
                }
        }
    }

    fun acceptVehicleTransfer(transferId: Long, code: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isTransferLoading.value = true
            _actionError.value = null
            repository.acceptTransfer(transferId, code)
                .onSuccess {
                    _activeTransfer.value = null
                    _isTransferLoading.value = false
                    loadVehicles()
                    loadPendingTransfers()
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isTransferLoading.value = false
                }
        }
    }

    fun cancelVehicleTransfer(transferId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isTransferLoading.value = true
            _actionError.value = null
            repository.cancelTransfer(transferId)
                .onSuccess {
                    _activeTransfer.value = null
                    _isTransferLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isTransferLoading.value = false
                }
        }
    }
}