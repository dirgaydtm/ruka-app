package com.example.ruka.feature.booking

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.viewmodel.MyBookingsViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

val pendingBooking = Booking(
    id = "b1", roomId = "r1", userId = "u1", date = LocalDate(2026, 11, 30),
    startTime = LocalTime(9, 0), endTime = LocalTime(11, 0), purpose = "Rapat himpunan", status = BookingStatus.PENDING,
)

class BookingListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeBookingRepository()

    @Test
    fun `my bookings are loaded on start`() {
        repo.bookings = Result.success(listOf(pendingBooking))

        assertEquals(listOf(pendingBooking), MyBookingsViewModel(repo).uiState.value.bookings)
    }

    @Test
    fun `failure is shown and can be retried`() {
        repo.bookings = Result.failure(RuntimeException("offline"))
        val vm = MyBookingsViewModel(repo)
        assertEquals("Gagal memuat peminjaman: offline", vm.uiState.value.error)

        repo.bookings = Result.success(emptyList())
        vm.load()
        assertEquals(null, vm.uiState.value.error)
    }
}
