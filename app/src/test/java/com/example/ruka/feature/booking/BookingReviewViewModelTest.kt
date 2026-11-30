package com.example.ruka.feature.booking

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.viewmodel.BookingReviewViewModel
import org.junit.Assert.assertEquals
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
}
