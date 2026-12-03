package com.universidad.motorlog.presentation.intervencion

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.universidad.motorlog.data.model.MaintenanceLogRequest
import com.universidad.motorlog.data.model.MaintenanceLogResponse
import com.universidad.motorlog.data.repository.MaintenanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class BitacoraUiState {
    object Loading : BitacoraUiState()
    data class Success(val logs: List<MaintenanceLogResponse>) : BitacoraUiState()
    data class Error(val message: String) : BitacoraUiState()
}

data class InterventionDraft(
    val categoryUi: String = "Preventiva", // Preventiva, Correctiva, Modificación
    val title: String = "",
    val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
    val mileage: String = "",
    val notes: String = "",
    val partNumbers: String = "",
    val compatibility: String = "",
    val provider: String = "",
    val cost: String = "",
    val mechanicName: String = "",
    val mechanicRating: Int? = null,
    val evidenceUris: List<Uri> = emptyList()
)

class MaintenanceViewModel(private val repository: MaintenanceRepository) : ViewModel() {

    private val _bitacoraState = MutableStateFlow<BitacoraUiState>(BitacoraUiState.Loading)
    val bitacoraState: StateFlow<BitacoraUiState> = _bitacoraState.asStateFlow()

    private val _draft = MutableStateFlow(InterventionDraft())
    val draft: StateFlow<InterventionDraft> = _draft.asStateFlow()

    private val _selectedLog = MutableStateFlow<MaintenanceLogResponse?>(null)
    val selectedLog: StateFlow<MaintenanceLogResponse?> = _selectedLog.asStateFlow()

    private val _selectedEvidenceIndex = MutableStateFlow(0)
    val selectedEvidenceIndex: StateFlow<Int> = _selectedEvidenceIndex.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _justCreated = MutableStateFlow(false)
    val justCreated: StateFlow<Boolean> = _justCreated.asStateFlow()

    fun clearError() {
        _actionError.value = null
    }

    fun startNewDraft(defaultMileage: Int = 0) {
        _actionError.value = null
        _justCreated.value = false
        _draft.value = InterventionDraft(
            mileage = if (defaultMileage > 0) defaultMileage.toString() else ""
        )
    }

    fun updateDraft(transform: (InterventionDraft) -> InterventionDraft) {
        _draft.value = transform(_draft.value)
    }

    fun selectLog(log: MaintenanceLogResponse, fromCreation: Boolean = false) {
        _selectedLog.value = log
        _justCreated.value = fromCreation
    }

    fun selectEvidenceIndex(index: Int) {
        _selectedEvidenceIndex.value = index
    }

    fun loadLogs(vehicleId: Long) {
        viewModelScope.launch {
            _bitacoraState.value = BitacoraUiState.Loading
            repository.getLogsByVehicle(vehicleId)
                .onSuccess { _bitacoraState.value = BitacoraUiState.Success(it) }
                .onFailure { _bitacoraState.value = BitacoraUiState.Error(it.message ?: "Error al cargar bitácora") }
        }
    }

    fun submitDraft(
        vehicleId: Long,
        context: Context,
        onSuccess: () -> Unit
    ) {
        val current = _draft.value
        val parsedMileage = current.mileage.filter { it.isDigit() }.toIntOrNull() ?: 0
        val parsedCost = current.cost.replace(",", ".").filter { it.isDigit() || it == '.' }.toDoubleOrNull()

        viewModelScope.launch {
            _isSaving.value = true
            _actionError.value = null

            val request = MaintenanceLogRequest(
                category = categoryUiToApi(current.categoryUi),
                title = current.title.trim(),
                mileage = parsedMileage,
                description = current.notes.trim().ifBlank { null },
                partNumbers = current.partNumbers.trim().ifBlank { null },
                compatibility = current.compatibility.trim().ifBlank { null },
                provider = current.provider.trim().ifBlank { null },
                cost = parsedCost,
                mechanicName = current.mechanicName.trim().ifBlank { null },
                mechanicRating = current.mechanicRating,
                date = current.date.trim()
            )

            repository.createLog(vehicleId, request)
                .onSuccess { created ->
                    var latestLog = created
                    for (uri in current.evidenceUris) {
                        repository.uploadEvidence(context, created.id, uri)
                            .onSuccess { updatedWithFile -> latestLog = updatedWithFile }
                    }
                    _selectedLog.value = latestLog
                    _justCreated.value = true
                    _isSaving.value = false
                    loadLogs(vehicleId)
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isSaving.value = false
                }
        }
    }

    fun updateExistingLog(
        logId: Long,
        vehicleId: Long,
        request: MaintenanceLogRequest,
        newEvidenceUris: List<Uri>,
        context: Context,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _actionError.value = null

            repository.updateLog(logId, request)
                .onSuccess { updated ->
                    var latestLog = updated
                    for (uri in newEvidenceUris) {
                        repository.uploadEvidence(context, logId, uri)
                            .onSuccess { updatedWithFile -> latestLog = updatedWithFile }
                    }
                    _selectedLog.value = latestLog
                    _justCreated.value = false
                    _isSaving.value = false
                    loadLogs(vehicleId)
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isSaving.value = false
                }
        }
    }

    fun deleteLog(logId: Long, vehicleId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isSaving.value = true
            _actionError.value = null
            repository.deleteLog(logId)
                .onSuccess {
                    _selectedLog.value = null
                    _isSaving.value = false
                    loadLogs(vehicleId)
                    onSuccess()
                }
                .onFailure {
                    _actionError.value = it.message
                    _isSaving.value = false
                }
        }
    }

    companion object {
        fun categoryUiToApi(ui: String): String = when {
            ui.contains("Correctiv", ignoreCase = true) -> "CORRECTIVO"
            ui.contains("Modif", ignoreCase = true) -> "MODIFICACION"
            else -> "PREVENTIVO"
        }

        fun categoryApiToUi(api: String): String = when (api.uppercase()) {
            "CORRECTIVO" -> "Correctiva"
            "MODIFICACION" -> "Modificación"
            else -> "Preventiva"
        }
    }
}