package com.example.ruka.feature.booking

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.viewmodel.BookingFormViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookingFormViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeBookingRepository()
    private val today = LocalDate(2026, 12, 7)
    private val tomorrow = LocalDate(2026, 12, 8)
    private val vm by lazy { BookingFormViewModel("r1", repo, now = { LocalDateTime(today, LocalTime(10, 30)) }) }

    @Test
    fun `opens on today with the room's taken slots`() {
        repo.taken = mapOf(today to listOf(LocalTime(13, 0) to LocalTime(15, 0)))

        assertEquals("GKM 3.1", vm.uiState.value.room?.name)
        assertEquals(today, vm.uiState.value.date)
        assertEquals(setOf(13, 14), vm.uiState.value.takenHours)
    }

    @Test
    fun `adjacent taps grow the selection, a far tap starts over`() {
        vm.onDateChange(tomorrow)
        vm.onSlotTap(9)
        vm.onSlotTap(10)
        vm.onSlotTap(8)
        assertEquals(listOf(8, 9, 10), vm.uiState.value.selectedHours)

        vm.onSlotTap(15)
        assertEquals(listOf(15), vm.uiState.value.selectedHours)
    }

    @Test
    fun `tapping an edge removes it, tapping the middle keeps only that slot`() {
        vm.onDateChange(tomorrow)
        listOf(9, 10, 11, 12).forEach(vm::onSlotTap)

        vm.onSlotTap(12)
        assertEquals(listOf(9, 10, 11), vm.uiState.value.selectedHours)

        vm.onSlotTap(10)
        assertEquals(listOf(10), vm.uiState.value.selectedHours)
    }

    @Test
    fun `taken and past slots cannot be picked`() {
        repo.taken = mapOf(today to listOf(LocalTime(13, 0) to LocalTime(14, 0)))

        vm.onSlotTap(10) // 10.00 already started at 10.30
        vm.onSlotTap(13)
        assertTrue(vm.uiState.value.selectedHours.isEmpty())
        assertEquals((7..10).toSet(), vm.uiState.value.pastHours)
    }

    @Test
    fun `changing day clears the selection and loads that day`() {
        repo.taken = mapOf(tomorrow to listOf(LocalTime(8, 0) to LocalTime(9, 0)))
        vm.onSlotTap(15)

        vm.onDateChange(tomorrow)

        assertTrue(vm.uiState.value.selectedHours.isEmpty())
        assertEquals(setOf(8), vm.uiState.value.takenHours)
        assertTrue(vm.uiState.value.pastHours.isEmpty())
    }

    @Test
    fun `submit needs a slot and a purpose`() {
        vm.onPurposeChange("Rapat himpunan")
        vm.submit()
        assertEquals("Pilih minimal satu jam", vm.uiState.value.error)

        vm.onSlotTap(15)
        vm.onPurposeChange("  ")
        vm.submit()
        assertEquals("Keperluan wajib diisi", vm.uiState.value.error)
        assertTrue(repo.created.isEmpty())
    }

    @Test
    fun `selected slots become one booking`() {
        vm.onDateChange(tomorrow)
        vm.onSlotTap(9)
        vm.onSlotTap(10)
        vm.onPurposeChange("  Rapat himpunan ")
        vm.submit()

        assertEquals(listOf(NewBooking("r1", tomorrow, LocalTime(9, 0), LocalTime(11, 0), "Rapat himpunan")), repo.created)
        assertTrue(vm.uiState.value.isSubmitted)
    }
}
