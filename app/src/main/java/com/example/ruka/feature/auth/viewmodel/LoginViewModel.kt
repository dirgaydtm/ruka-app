package com.example.ruka.feature.auth.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.auth.data.repository.AuthRepository
import com.example.ruka.feature.auth.data.repository.InvalidCredentialsException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false,
)

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun submit() {
        val state = _uiState.value
        val email = state.email.trim()
        val error = when {
            email.isEmpty() -> "Email wajib diisi"
            state.password.isEmpty() -> "Password wajib diisi"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.signIn(email, state.password)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSuccess = true) } }
                .onFailure { e ->
                    val message = if (e is InvalidCredentialsException) "Email atau password salah" else "Gagal masuk: ${e.userMessage()}"
                    _uiState.update { it.copy(isLoading = false, error = message) }
                }
        }
    }
}
