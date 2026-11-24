package com.example.ruka.feature.booking

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.viewmodel.BookingFormViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookingFormViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeBookingRepository()
    private val today = LocalDate(2026, 11, 24)
    private val vm by lazy { BookingFormViewModel("r1", repo, today = { today }) }

    private fun fillValidForm() {
        vm.onDateChange(LocalDate(2026, 11, 26))
        vm.onStartTimeChange(LocalTime(9, 0))
        vm.onEndTimeChange(LocalTime(11, 0))
        vm.onPurposeChange("  Rapat himpunan ")
    }

    @Test
    fun `shows the room being booked`() {
        assertEquals("Lab Komputer 2", vm.uiState.value.room?.name)
    }

    @Test
    fun `date in the past is rejected`() {
        fillValidForm()
        vm.onDateChange(LocalDate(2026, 11, 23))
        vm.submit()

        assertEquals("Tanggal tidak boleh di masa lalu", vm.uiState.value.error)
        assertTrue(repo.created.isEmpty())
    }

    @Test
    fun `end time must be after start time`() {
        fillValidForm()
        vm.onEndTimeChange(LocalTime(9, 0))
        vm.submit()

        assertEquals("Jam selesai harus setelah jam mulai", vm.uiState.value.error)
        assertTrue(repo.created.isEmpty())
    }

    @Test
    fun `purpose is required`() {
        fillValidForm()
        vm.onPurposeChange("   ")
        vm.submit()

        assertEquals("Keperluan wajib diisi", vm.uiState.value.error)
    }

    @Test
    fun `booking today is allowed and sends the request`() {
        fillValidForm()
        vm.onDateChange(today)
        vm.submit()

        assertEquals(
            listOf(NewBooking("r1", today, LocalTime(9, 0), LocalTime(11, 0), "Rapat himpunan")),
            repo.created,
        )
        assertTrue(vm.uiState.value.isSubmitted)
    }
}
