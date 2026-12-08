package com.example.ruka.feature.room.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.core.util.Slots
import com.example.ruka.core.util.gkmFloor
import com.example.ruka.core.util.userMessage
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.repository.RoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class RoomListUiState(
    val isLoading: Boolean = false,
    val rooms: List<Room> = emptyList(),
    /** Start hours already approved today, per room id. Rooms with no bookings are absent. */
    val occupiedHours: Map<String, Set<Int>> = emptyMap(),
    /** Today's slots that already started; same for every room. */
    val pastHours: Set<Int> = emptySet(),
    val error: String? = null,
) {
    /** Rooms grouped by GKM floor, lowest floor first; rooms without a floor number go last. */
    val floors: List<Pair<Int?, List<Room>>>
        get() = rooms.groupBy { gkmFloor(it.name) }.toList().sortedBy { it.first ?: Int.MAX_VALUE }
            .map { (floor, list) -> floor to list.sortedBy { it.name } }
}

class RoomListViewModel(
    private val repo: RoomRepository,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {
    private val _uiState = MutableStateFlow(RoomListUiState())
    val uiState: StateFlow<RoomListUiState> = _uiState.asStateFlow()

    init { loadRooms() }

    fun loadRooms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getRooms()
                .onSuccess { rooms -> _uiState.update { it.copy(isLoading = false, rooms = rooms) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat ruang: ${e.userMessage()}") } }
            // Availability strip is a bonus; the catalog still works without it.
            val current = now()
            _uiState.update { s -> s.copy(pastHours = Slots.hours.filterTo(mutableSetOf()) { it <= current.hour }) }
            repo.getDayOccupancy(current.date).onSuccess { byRoom ->
                _uiState.update { s -> s.copy(occupiedHours = byRoom.mapValues { Slots.occupied(it.value) }) }
            }
        }
    }
}
