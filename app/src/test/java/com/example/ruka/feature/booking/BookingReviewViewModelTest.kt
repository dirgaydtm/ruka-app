package com.example.ruka.feature.booking

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.repository.ScheduleConflictException
import com.example.ruka.feature.booking.viewmodel.BookingReviewViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookingReviewViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeBookingRepository()
    private val approved = pendingBooking.copy(id = "b2", status = BookingStatus.APPROVED)
    private val rejected = pendingBooking.copy(id = "b3", status = BookingStatus.REJECTED)

    @Test
    fun `pengelola sees pending requests first`() {
        repo.bookings = Result.success(listOf(approved, pendingBooking, rejected))
        val vm = BookingReviewViewModel(repo)

        assertEquals(BookingStatus.PENDING, vm.uiState.value.filter)
        assertEquals(listOf(pendingBooking), vm.uiState.value.visible)
    }

    @Test
    fun `filter switches between statuses and all`() {
        repo.bookings = Result.success(listOf(approved, pendingBooking, rejected))
        val vm = BookingReviewViewModel(repo)

        vm.onFilterChange(BookingStatus.APPROVED)
        assertEquals(listOf(approved), vm.uiState.value.visible)

        vm.onFilterChange(null)
        assertEquals(listOf(approved, pendingBooking, rejected), vm.uiState.value.visible)
    }

    @Test
    fun `approve sends decision with note and reloads`() {
        repo.bookings = Result.success(listOf(pendingBooking))
        val vm = BookingReviewViewModel(repo)
        repo.bookings = Result.success(listOf(pendingBooking.copy(status = BookingStatus.APPROVED)))

        vm.approve("b1", "  Kunci di pos satpam ")

        assertEquals(Triple("b1", BookingStatus.APPROVED, "Kunci di pos satpam"), repo.reviews.single())
        assertEquals("Peminjaman disetujui", vm.uiState.value.message)
        assertTrue(vm.uiState.value.visible.isEmpty())
    }

    @Test
    fun `approving an overlapping booking says schedule conflict`() {
        repo.bookings = Result.success(listOf(pendingBooking))
        repo.reviewResult = Result.failure(ScheduleConflictException())
        val vm = BookingReviewViewModel(repo)

        vm.approve("b1", "")

        assertEquals("Jadwal bentrok dengan peminjaman lain", vm.uiState.value.message)
        assertEquals(listOf(pendingBooking), vm.uiState.value.visible)
    }

    @Test
    fun `reject needs a reason`() {
        repo.bookings = Result.success(listOf(pendingBooking))
        val vm = BookingReviewViewModel(repo)

        vm.reject("b1", "  ")
        assertEquals("Alasan penolakan wajib diisi", vm.uiState.value.message)
        assertTrue(repo.reviews.isEmpty())

        vm.reject("b1", "Ruang dipakai ujian")
        assertEquals(Triple("b1", BookingStatus.REJECTED, "Ruang dipakai ujian"), repo.reviews.single())
    }
}
