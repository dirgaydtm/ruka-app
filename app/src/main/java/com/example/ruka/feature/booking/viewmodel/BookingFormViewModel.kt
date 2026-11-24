package com.example.ruka.feature.booking.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary
import com.example.ruka.feature.booking.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class BookingFormUiState(
    val room: RoomSummary? = null,
    val date: LocalDate? = null,
    val startTime: LocalTime? = null,
    val endTime: LocalTime? = null,
    val purpose: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmitted: Boolean = false,
)

class BookingFormViewModel(
    private val roomId: String,
    private val repo: BookingRepository,
    private val today: () -> LocalDate = { Clock.System.todayIn(TimeZone.currentSystemDefault()) },
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingFormUiState())
    val uiState: StateFlow<BookingFormUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getRoom(roomId)
                .onSuccess { room -> _uiState.update { it.copy(room = room) } }
                .onFailure { e -> _uiState.update { it.copy(error = "Gagal memuat ruang: ${e.userMessage()}") } }
        }
    }

    fun onDateChange(value: LocalDate) = _uiState.update { it.copy(date = value, error = null) }
    fun onStartTimeChange(value: LocalTime) = _uiState.update { it.copy(startTime = value, error = null) }
    fun onEndTimeChange(value: LocalTime) = _uiState.update { it.copy(endTime = value, error = null) }
    fun onPurposeChange(value: String) = _uiState.update { it.copy(purpose = value, error = null) }

    fun submit() {
        val s = _uiState.value
        val purpose = s.purpose.trim()
        val error = when {
            s.date == null -> "Tanggal wajib dipilih"
            s.date < today() -> "Tanggal tidak boleh di masa lalu"
            s.startTime == null || s.endTime == null -> "Jam mulai dan selesai wajib dipilih"
            s.endTime <= s.startTime -> "Jam selesai harus setelah jam mulai"
            purpose.isEmpty() -> "Keperluan wajib diisi"
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }
        val booking = NewBooking(roomId, s.date!!, s.startTime!!, s.endTime!!, purpose)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.createBooking(booking)
                .onSuccess { _uiState.update { it.copy(isLoading = false, isSubmitted = true) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal mengajukan: ${e.userMessage()}") } }
        }
    }
}
