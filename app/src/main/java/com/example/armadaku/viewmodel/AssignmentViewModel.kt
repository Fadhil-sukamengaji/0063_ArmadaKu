package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.armadaku.model.AssignmentDto
import com.example.armadaku.model.BusDto
import com.example.armadaku.model.UserDto
import com.example.armadaku.network.RetrofitClient
import com.example.armadaku.network.TokenManager
import com.example.armadaku.repository.ArmadaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AssignmentUiState(
    val assignments: List<AssignmentDto> = emptyList(),
    val availableBuses: List<BusDto> = emptyList(),
    val drivers: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class AssignmentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArmadaRepository(
        RetrofitClient.getApiService(application),
        TokenManager(application)
    )

    private val _uiState = MutableStateFlow(AssignmentUiState())
    val uiState: StateFlow<AssignmentUiState> = _uiState.asStateFlow()

    init {
        loadAssignments()
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun onSearchChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        loadAssignments(newQuery)
    }

    fun loadAssignments(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAssignments(query.ifBlank { null })
                .onSuccess { list ->
                    _uiState.update { it.copy(assignments = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadFormOptions() {
        viewModelScope.launch {
            repository.getBuses().onSuccess { buses ->
                _uiState.update { it.copy(availableBuses = buses) }
            }
            repository.getUsers().onSuccess { users ->
                _uiState.update { it.copy(drivers = users.filter { u -> u.role == "DRIVER" }) }
            }
        }
    }

    fun saveAssignment(
        id: Int?,
        busId: Int,
        driverId: Int,
        ruteAsal: String,
        ruteTujuan: String,
        tanggalBerangkat: String,
        catatanTugas: String,
        statusTugas: String,
        onSuccess: () -> Unit
    ) {
        if (busId <= 0 || driverId <= 0 || ruteAsal.isBlank() || ruteTujuan.isBlank() || tanggalBerangkat.isBlank()) {
            _uiState.update { it.copy(actionMessage = "Bus, pengemudi, rute asal/tujuan, dan tanggal wajib diisi") }
            return
        }

        val dto = AssignmentDto(
            id = id ?: 0,
            bus_id = busId,
            driver_id = driverId,
            rute_asal = ruteAsal.trim(),
            rute_tujuan = ruteTujuan.trim(),
            tanggal_berangkat = tanggalBerangkat.trim(),
            catatan_tugas = catatanTugas.trim().ifBlank { null },
            status_tugas = statusTugas
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = if (id == null) repository.createAssignment(dto) else repository.updateAssignment(id, dto)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = if (id == null) "Penugasan berhasil dibuat" else "Penugasan diperbarui"
                        )
                    }
                    loadAssignments()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }

    fun updateStatusDriver(id: Int, newStatus: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.updateAssignmentStatus(id, newStatus)
                .onSuccess {
                    _uiState.update {
                        it.copy(isLoading = false, actionMessage = "Status perjalanan diperbarui ke $newStatus")
                    }
                    loadAssignments()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }

    fun deleteAssignment(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.deleteAssignment(id)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Penugasan dihapus") }
                    loadAssignments()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }
}