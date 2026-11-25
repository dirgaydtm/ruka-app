package com.example.ruka.feature.room.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddRoomUiState(
    val name: String = "",
    val building: String = "",
    val capacity: String = "",
    val facilities: String = "",
    val photo: ByteArray? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false,
)

class AddRoomViewModel(private val repo: RoomRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AddRoomUiState())
    val uiState: StateFlow<AddRoomUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, error = null) }
    fun onBuildingChange(value: String) = _uiState.update { it.copy(building = value, error = null) }
    fun onCapacityChange(value: String) = _uiState.update { it.copy(capacity = value, error = null) }
    fun onFacilitiesChange(value: String) = _uiState.update { it.copy(facilities = value, error = null) }
    fun onPhotoPicked(bytes: ByteArray) = _uiState.update { it.copy(photo = bytes, error = null) }
    fun onError(message: String) = _uiState.update { it.copy(error = message) }

    fun submit() {
        val s = _uiState.value
        val capacity = s.capacity.trim().toIntOrNull()
        val error = when {
            s.name.isBlank() -> "Nama ruang wajib diisi"
            s.building.isBlank() -> "Gedung wajib diisi"
            capacity == null || capacity <= 0 -> "Kapasitas harus angka lebih dari 0"
            s.photo == null -> "Foto ruang wajib diunggah"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        val room = NewRoom(s.name.trim(), s.building.trim(), capacity!!, s.facilities.trim().ifEmpty { null })
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.addRoom(room, s.photo!!)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSaved = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal menyimpan ruang: ${e.userMessage()}") } }
        }
    }
}
