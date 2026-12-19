package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.armadaku.model.RegisterRequest
import com.example.armadaku.model.UserDto
import com.example.armadaku.network.RetrofitClient
import com.example.armadaku.network.TokenManager
import com.example.armadaku.repository.ArmadaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserUiState(
    val users: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ArmadaRepository(
        RetrofitClient.getApiService(application),
        TokenManager(application)
    )

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun onSearchChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
        loadUsers(newQuery)
    }

    fun loadUsers(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getUsers(query.ifBlank { null })
                .onSuccess { list ->
                    _uiState.update { it.copy(users = list, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun saveUser(
        id: Int?,
        nama: String,
        email: String,
        noTelepon: String,
        role: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        if (nama.isBlank() || email.isBlank() || noTelepon.isBlank()) {
            _uiState.update { it.copy(actionMessage = "Nama, email, dan nomor telepon wajib diisi") }
            return
        }
        if (id == null && password.length < 8) {
            _uiState.update { it.copy(actionMessage = "Password pengguna baru minimal 8 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = if (id == null) {
                repository.createUser(
                    RegisterRequest(
                        nama_lengkap = nama.trim(),
                        email = email.trim(),
                        password = password,
                        no_telepon = noTelepon.trim(),
                        role = role
                    )
                )
            } else {
                repository.updateUser(
                    id,
                    UserDto(
                        id = id,
                        nama_lengkap = nama.trim(),
                        email = email.trim(),
                        no_telepon = noTelepon.trim(),
                        role = role
                    )
                )
            }

            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            actionMessage = if (id == null) "Pengguna baru ditambahkan" else "Data pengguna diperbarui"
                        )
                    }
                    loadUsers()
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }

    fun deleteUser(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.deleteUser(id)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, actionMessage = "Pengguna berhasil dihapus") }
                    loadUsers()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, actionMessage = err.message) }
                }
        }
    }
}