package com.example.ruka.core.session

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object SignedOut : SessionUiState
    data class SignedIn(val userId: String, val role: Role) : SessionUiState
    data class Error(val message: String) : SessionUiState
}

/** Activity-scoped: decides Splash vs Login vs Home and holds the user's role. */
class SessionViewModel(private val repo: SessionRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    private var userId: String? = null

    init {
        viewModelScope.launch {
            repo.authStatus.collectLatest { status ->
                when (status) {
                    AuthStatus.Loading -> _uiState.value = SessionUiState.Loading
                    AuthStatus.SignedOut -> {
                        userId = null
                        _uiState.value = SessionUiState.SignedOut
                    }
                    is AuthStatus.SignedIn -> {
                        userId = status.userId
                        loadRole(status.userId)
                    }
                }
            }
        }
    }

    fun retry() {
        userId?.let { id -> viewModelScope.launch { loadRole(id) } }
    }

    fun signOut() {
        viewModelScope.launch { repo.signOut() }
    }

    private suspend fun loadRole(id: String) {
        _uiState.value = SessionUiState.Loading
        repo.getRole(id)
            .onSuccess { _uiState.value = SessionUiState.SignedIn(id, it) }
            .onFailure { _uiState.value = SessionUiState.Error("Gagal memuat profil: ${it.userMessage()}") }
    }
}
