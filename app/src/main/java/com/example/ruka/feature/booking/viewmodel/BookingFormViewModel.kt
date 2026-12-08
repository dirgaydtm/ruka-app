package com.example.ruka.feature.booking.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.core.util.Slots
import com.example.ruka.core.util.userMessage
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary
import com.example.ruka.feature.booking.data.repository.BookingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class BookingFormUiState(
    val room: RoomSummary? = null,
    val today: LocalDate? = null,
    val date: LocalDate? = null,
    val takenHours: Set<Int> = emptySet(),
    val pastHours: Set<Int> = emptySet(),
    /** Always one contiguous run of start hours, ascending. */
    val selectedHours: List<Int> = emptyList(),
    val isSlotsLoading: Boolean = false,
    val purpose: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false,
)

/** Cinema-style picker: tap hour slots on a day, then send them as one booking. */
class BookingFormViewModel(
    private val roomId: String,
    private val repo: BookingRepository,
    private val now: () -> LocalDateTime = { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()) },
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingFormUiState(today = now().date))
    val uiState: StateFlow<BookingFormUiState> = _uiState.asStateFlow()

    private var slotsJob: Job? = null

    init {
        viewModelScope.launch {
            repo.getRoom(roomId)
                .onSuccess { room -> _uiState.update { it.copy(room = room) } }
                .onFailure { e -> _uiState.update { it.copy(error = "Gagal memuat ruang: ${e.userMessage()}") } }
        }
        onDateChange(now().date)
    }

    fun onDateChange(date: LocalDate) {
        val current = now()
        // A slot that already started today can't be booked anymore.
        val past = if (date == current.date) Slots.hours.filterTo(mutableSetOf()) { it <= current.hour } else emptySet()
        _uiState.update { it.copy(date = date, pastHours = past, takenHours = emptySet(), selectedHours = emptyList(), error = null) }
        slotsJob?.cancel()
        slotsJob = viewModelScope.launch {
            _uiState.update { it.copy(isSlotsLoading = true) }
            repo.getTakenTimes(roomId, date)
                .onSuccess { times -> _uiState.update { it.copy(isSlotsLoading = false, takenHours = Slots.occupied(times)) } }
                .onFailure { e -> _uiState.update { it.copy(isSlotsLoading = false, error = "Gagal memuat jadwal: ${e.userMessage()}") } }
        }
    }

    fun onSlotTap(hour: Int) {
        val s = _uiState.value
        if (hour in s.takenHours || hour in s.pastHours || hour !in Slots.hours) return
        val sel = s.selectedHours
        val next = when {
            sel.isEmpty() -> listOf(hour)
            hour == sel.first() || hour == sel.last() -> sel - hour
            hour in sel -> listOf(hour)
            hour == sel.first() - 1 -> listOf(hour) + sel
            hour == sel.last() + 1 -> sel + hour
            else -> listOf(hour)
        }
        _uiState.update { it.copy(selectedHours = next, error = null) }
    }

    fun onPurposeChange(value: String) = _uiState.update { it.copy(purpose = value, error = null) }

    fun submit() {
        val s = _uiState.value
        val purpose = s.purpose.trim()
        val error = when {
            s.selectedHours.isEmpty() -> "Pilih minimal satu jam"
            purpose.isEmpty() -> "Keperluan wajib diisi"
            else -> null
        }
        if (error != null || s.date == null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        val booking = NewBooking(roomId, s.date, LocalTime(s.selectedHours.first(), 0), LocalTime(s.selectedHours.last() + 1, 0), purpose)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.createBooking(booking)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSubmitted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal mengajukan: ${e.userMessage()}") } }
        }
    }
}
