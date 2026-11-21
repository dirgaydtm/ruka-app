package com.example.ruka.feature.auth.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.auth.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RegisterResult { SignedIn, NeedsLogin }

data class RegisterUiState(
    val fullName: String = "",
    val nim: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val result: RegisterResult? = null,
)

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value, error = null) }
    fun onNimChange(value: String) = _uiState.update { it.copy(nim = value, error = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, error = null) }

    fun submit() {
        val s = _uiState.value
        val fullName = s.fullName.trim()
        val nim = s.nim.trim()
        val email = s.email.trim()
        val error = when {
            fullName.isEmpty() -> "Nama lengkap wajib diisi"
            nim.isEmpty() -> "NIM wajib diisi"
            !nim.all(Char::isDigit) -> "NIM hanya boleh angka"
            email.isEmpty() -> "Email wajib diisi"
            s.password.length < 6 -> "Password minimal 6 karakter"
            s.password != s.confirmPassword -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.signUp(fullName, nim, email, s.password)
                .onSuccess { hasSession ->
                    val result = if (hasSession) RegisterResult.SignedIn else RegisterResult.NeedsLogin
                    _uiState.update { it.copy(isLoading = false, result = result) }
                }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal daftar: ${e.userMessage()}") } }
        }
    }
}
