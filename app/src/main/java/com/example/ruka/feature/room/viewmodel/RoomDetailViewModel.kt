package com.example.ruka.feature.room.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.model.RoomSchedule
import com.example.ruka.feature.room.data.repository.RoomRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class RoomDetailUiState(
    val isLoading: Boolean = false,
    val room: Room? = null,
    val error: String? = null,
    val today: LocalDate? = null,
    /** Hour of day right now; today's slots up to it are over. */
    val currentHour: Int = -1,
    val date: LocalDate? = null,
    val schedule: List<RoomSchedule> = emptyList(),
    val isScheduleLoading: Boolean = false,
    val scheduleError: String? = null,
)

class RoomDetailViewModel(
    private val roomId: String,
    private val repo: RoomRepository,
    now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {
    private val _uiState = now().let { MutableStateFlow(RoomDetailUiState(today = it.date, date = it.date, currentHour = it.hour)) }
    val uiState: StateFlow<RoomDetailUiState> = _uiState.asStateFlow()

    private var scheduleJob: Job? = null

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getRoom(roomId)
                .onSuccess { room -> _uiState.update { it.copy(isLoading = false, room = room) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat ruang: ${e.userMessage()}") } }
        }
        loadSchedule()
    }

    fun onDateChange(date: LocalDate) {
        _uiState.update { it.copy(date = date) }
        loadSchedule()
    }

    private fun loadSchedule() {
        val date = _uiState.value.date ?: return
        scheduleJob?.cancel() // a fast date switch must not show the older day's result
        scheduleJob = viewModelScope.launch {
            _uiState.update { it.copy(isScheduleLoading = true, scheduleError = null) }
            repo.getSchedule(roomId, date)
                .onSuccess { list -> _uiState.update { it.copy(isScheduleLoading = false, schedule = list) } }
                .onFailure { e -> _uiState.update { it.copy(isScheduleLoading = false, scheduleError = "Gagal memuat jadwal: ${e.userMessage()}") } }
        }
    }
}
