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

    val currentUser: StateFlow<UserDto?> = tokenManager.userFlow.stateIn(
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

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onLoggedOut()
        }
    }
}