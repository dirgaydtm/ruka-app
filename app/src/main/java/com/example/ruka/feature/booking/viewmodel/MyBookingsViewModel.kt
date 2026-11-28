package com.example.ruka.feature.booking.viewmodel

import com.example.ruka.core.util.userMessage
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookingListUiState(
    val isLoading: Boolean = false,
    val bookings: List<Booking> = emptyList(),
    val error: String? = null,
)

/** Mahasiswa's own booking history. */
class MyBookingsViewModel(private val repo: BookingRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(BookingListUiState())
    val uiState: StateFlow<BookingListUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repo.getMyBookings()
                .onSuccess { list -> _uiState.update { it.copy(isLoading = false, bookings = list) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = "Gagal memuat peminjaman: ${e.userMessage()}") } }
        }
    }
}
