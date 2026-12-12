package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.armadaku.model.BusDto
import com.example.armadaku.network.RetrofitClient
import com.example.armadaku.network.TokenManager
import com.example.armadaku.repository.ArmadaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BusUiState(
    val buses: List<BusDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class BusViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArmadaRepository(
        RetrofitClient.getApiService(application),
        TokenManager(application)
    )

    private val _uiState = MutableStateFlow(BusUiState())
    val uiState: StateFlow<BusUiState> = _uiState.asStateFlow()

    init {
        loadBuses()
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun onSearchChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        loadBuses(newQuery)
    }

    fun loadBuses(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getBuses(query.ifBlank { null })
                .onSuccess { list ->
                    _uiState.update { it.copy(buses = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun saveBus(
        id: Int?,
        nomorPlat: String,
        merkKaroseri: String,
        kapasitasStr: String,
        statusBus: String,
        onSuccess: () -> Unit
    ) {
        val kapasitas = kapasitasStr.toIntOrNull()
        if (nomorPlat.isBlank() || merkKaroseri.isBlank() || kapasitas == null || kapasitas <= 0) {
            _uiState.update { it.copy(actionMessage = "Semua kolom wajib diisi dengan kapasitas kursi valid") }
            return
        }

        val dto = BusDto(
            id = id ?: 0,
            nomor_plat = nomorPlat.trim().uppercase(),
            merk_karoseri = merkKaroseri.trim(),
            kapasitas_kursi = kapasitas,
            status_bus = statusBus
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = if (id == null) repository.createBus(dto) else repository.updateBus(id, dto)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = if (id == null) "Armada bus ditambahkan" else "Data bus diperbarui"
                        )
                    }
                    loadBuses()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }

    fun deleteBus(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.deleteBus(id)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Armada bus dihapus") }
                    loadBuses()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }
}