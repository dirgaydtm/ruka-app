package com.example.ruka.feature.room.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoomDetailUiState(
    val isLoading: Boolean = false,
    val room: Room? = null,
    val error: String? = null,
)

class RoomDetailViewModel(private val roomId: String, private val repo: RoomRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RoomDetailUiState())
    val uiState: StateFlow<RoomDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getRoom(roomId)
                .onSuccess { room -> _uiState.update { it.copy(isLoading = false, room = room) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat ruang: ${e.userMessage()}") } }
        }
    }
}
