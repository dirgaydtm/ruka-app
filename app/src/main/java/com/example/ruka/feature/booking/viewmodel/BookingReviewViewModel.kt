package com.example.ruka.feature.booking.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.repository.BookingRepository
import com.example.ruka.feature.booking.data.repository.ScheduleConflictException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingReviewUiState(
    val isLoading: Boolean = false,
    val bookings: List<Booking> = emptyList(),
    /** null = semua status */
    val filter: BookingStatus? = BookingStatus.PENDING,
    val error: String? = null,
    /** One-shot feedback after approve/reject, shown as a snackbar. */
    val message: String? = null,
    val processingId: String? = null,
) {
    val visible: List<Booking> get() = if (filter == null) bookings else bookings.filter { it.status == filter }
}

/** Pengelola's "Pengajuan" tab. */
class BookingReviewViewModel(private val repo: BookingRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingReviewUiState())
    val uiState: StateFlow<BookingReviewUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getAllBookings()
                .onSuccess { list -> _uiState.update { it.copy(isLoading = false, bookings = list) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat pengajuan: ${e.userMessage()}") } }
        }
    }

    fun onFilterChange(filter: BookingStatus?) = _uiState.update { it.copy(filter = filter) }

    fun approve(bookingId: String, note: String) = review(bookingId, BookingStatus.APPROVED, note.trim().ifEmpty { null })

    fun reject(bookingId: String, note: String) {
        val reason = note.trim()
        if (reason.isEmpty()) {
            _uiState.update { it.copy(message = "Alasan penolakan wajib diisi") }
            return
        }
        review(bookingId, BookingStatus.REJECTED, reason)
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    private fun review(bookingId: String, status: BookingStatus, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(processingId = bookingId) }
            repo.review(bookingId, status, note)
                .onSuccess {
                    val done = if (status == BookingStatus.APPROVED) "Peminjaman disetujui" else "Peminjaman ditolak"
                    _uiState.update { it.copy(processingId = null, message = done) }
                    load()
                }
                .onFailure { e ->
                    val message = if (e is ScheduleConflictException) "Jadwal bentrok dengan peminjaman lain" else "Gagal menyimpan keputusan: ${e.userMessage()}"
                    _uiState.update { it.copy(processingId = null, message = message) }
                }
        }
    }
}
