package com.example.ruka.feature.profile.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.profile.data.model.Profile
import com.example.ruka.feature.profile.data.model.ProfileUpdate
import com.example.ruka.feature.profile.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: Profile? = null,
    val email: String? = null,
    val fullName: String = "",
    val nim: String = "",
    val isSaving: Boolean = false,
    val isUploading: Boolean = false,
    val error: String? = null,
    /** One-shot snackbar text. */
    val message: String? = null,
)

class ProfileViewModel(private val repo: ProfileRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, email = repo.getEmail()) }
            repo.getProfile()
                .onSuccess { p -> _uiState.update { it.copy(isLoading = false, profile = p, fullName = p.fullName, nim = p.nim.orEmpty()) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat profil: ${e.userMessage()}") } }
        }
    }

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value) }
    fun onNimChange(value: String) = _uiState.update { it.copy(nim = value) }
    fun onMessageShown() = _uiState.update { it.copy(message = null) }
    fun onError(message: String) = _uiState.update { it.copy(message = message) }

    fun onAvatarPicked(photo: ByteArray) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            repo.uploadAvatar(photo)
                .onSuccess { url ->
                    _uiState.update { it.copy(isUploading = false, profile = it.profile?.copy(avatarUrl = url), message = "Foto profil diperbarui") }
                }
                .onFailure { e -> _uiState.update { it.copy(isUploading = false, message = "Gagal unggah foto: ${e.userMessage()}") } }
        }
    }

    fun save() {
        val s = _uiState.value
        val fullName = s.fullName.trim()
        val nim = s.nim.trim()
        val error = when {
            fullName.isEmpty() -> "Nama lengkap wajib diisi"
            !nim.all(Char::isDigit) -> "NIM hanya boleh angka"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(message = error) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val update = ProfileUpdate(fullName, nim.ifEmpty { null })
            repo.updateProfile(update)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, profile = it.profile?.copy(fullName = update.fullName, nim = update.nim), message = "Profil disimpan") }
                }
                .onFailure { e -> _uiState.update { it.copy(isSaving = false, message = "Gagal menyimpan: ${e.userMessage()}") } }
        }
    }
}
