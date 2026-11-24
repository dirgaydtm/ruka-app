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

data class RoomListUiState(
    val isLoading: Boolean = false,
    val rooms: List<Room> = emptyList(),
    val error: String? = null,
)

class RoomListViewModel(private val repo: RoomRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RoomListUiState())
    val uiState: StateFlow<RoomListUiState> = _uiState.asStateFlow()

    init { loadRooms() }

    fun loadRooms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getRooms()
                .onSuccess { rooms -> _uiState.update { it.copy(isLoading = false, rooms = rooms) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat ruang: ${e.userMessage()}") } }
        }
    }
}
