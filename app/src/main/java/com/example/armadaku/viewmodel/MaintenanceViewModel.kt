package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.armadaku.model.BusDto
import com.example.armadaku.model.MaintenanceDto
import com.example.armadaku.network.RetrofitClient
import com.example.armadaku.network.TokenManager
import com.example.armadaku.repository.ArmadaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MaintenanceUiState(
    val maintenances: List<MaintenanceDto> = emptyList(),
    val buses: List<BusDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class MaintenanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArmadaRepository(
        RetrofitClient.getApiService(application),
        TokenManager(application)
    )

    private val _uiState = MutableStateFlow(MaintenanceUiState())
    val uiState: StateFlow<MaintenanceUiState> = _uiState.asStateFlow()

    init {
        loadMaintenances()
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun onSearchChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        loadMaintenances(newQuery)
    }

    fun loadMaintenances(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMaintenances(query.ifBlank { null })
                .onSuccess { list ->
                    _uiState.update { it.copy(maintenances = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun loadBuses() {
        viewModelScope.launch {
            repository.getBuses().onSuccess { list ->
                _uiState.update { it.copy(buses = list) }
            }
        }
    }

    fun saveMaintenance(
        id: Int?,
        busId: Int,
        tanggalServis: String,
        jenisPerawatan: String,
        keteranganTeknis: String,
        odometerStr: String,
        statusServis: String,
        onSuccess: () -> Unit
    ) {
        val odometer = odometerStr.toIntOrNull()
        if (busId <= 0 || tanggalServis.isBlank() || jenisPerawatan.isBlank() || odometer == null || odometer < 0) {
            _uiState.update { it.copy(actionMessage = "Bus, tanggal, jenis perawatan, dan odometer wajib diisi valid") }
            return
        }

        val dto = MaintenanceDto(
            id = id ?: 0,
            bus_id = busId,
            tanggal_servis = tanggalServis.trim(),
            jenis_perawatan = jenisPerawatan.trim(),
            keterangan_teknis = keteranganTeknis.trim().ifBlank { null },
            odometer_km = odometer,
            status_servis = statusServis
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = if (id == null) repository.createMaintenance(dto) else repository.updateMaintenance(id, dto)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = if (id == null) "Riwayat perawatan ditambahkan" else "Riwayat perawatan diperbarui"
                        )
                    }
                    loadMaintenances()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }

    fun deleteMaintenance(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.deleteMaintenance(id)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Riwayat perawatan dihapus") }
                    loadMaintenances()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }
}