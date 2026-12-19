package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.armadaku.model.RegisterRequest
import com.example.armadaku.model.UserDto
import com.example.armadaku.network.RetrofitClient
import com.example.armadaku.network.TokenManager
import com.example.armadaku.repository.ArmadaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)
    private val repository = ArmadaRepository(RetrofitClient.getApiService(application), tokenManager)

    private val _updatedUser = MutableStateFlow<UserDto?>(null)

    val currentUser: StateFlow<UserDto?> = combine(
        tokenManager.userFlow,
        _updatedUser
    ) { savedUser, updated ->
        if (savedUser == null) null else updated?.takeIf { it.id == savedUser.id } ?: savedUser
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun login(email: String, password: String, onSuccess: (UserDto) -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.login(email.trim(), password)
                .onSuccess { user ->
                    _updatedUser.value = null
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(user)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun register(
        nama: String,
        email: String,
        noTelepon: String,
        password: String,
        konfirmasi: String,
        onSuccess: () -> Unit
    ) {
        if (nama.isBlank() || email.isBlank() || noTelepon.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }
        if (password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Password minimal 8 karakter") }
            return
        }
        if (password != konfirmasi) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.register(RegisterRequest(nama.trim(), email.trim(), password, noTelepon.trim(), "DRIVER"))
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false, successMessage = msg) }
                    onSuccess()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun updateProfile(
        namaBaru: String,
        noTeleponBaru: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val user = currentUser.value ?: return
        if (namaBaru.isBlank() || noTeleponBaru.isBlank()) {
            onError("Nama lengkap dan nomor telepon wajib diisi")
            return
        }

        val updatedDto = user.copy(
            nama_lengkap = namaBaru.trim(),
            no_telepon = noTeleponBaru.trim()
        )

        viewModelScope.launch {
            repository.updateUser(user.id, updatedDto)
                .onSuccess {
                    _updatedUser.value = updatedDto
                    onSuccess("Profil berhasil diperbarui")
                }
                .onFailure { err ->
                    onError(err.message ?: "Gagal memperbarui profil")
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            _updatedUser.value = null
            repository.logout()
            onLoggedOut()
        }
    }
}