package com.example.ruka.feature.room

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.room.data.model.RoomSchedule
import com.example.ruka.feature.room.viewmodel.RoomDetailViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoomDetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeRoomRepository()
    private val today = LocalDate(2026, 11, 28)
    private val rapat = RoomSchedule(LocalTime(9, 0), LocalTime(11, 0), "Rapat himpunan")
    private val kuliah = RoomSchedule(LocalTime(13, 0), LocalTime(15, 0), "Kuliah pengganti")

    private fun viewModel(roomId: String) = RoomDetailViewModel(roomId, repo, now = { LocalDateTime(today, LocalTime(6, 0)) })

    @Test
    fun `loads the selected room`() {
        assertEquals(gkm1, viewModel("r2").uiState.value.room)
    }

    @Test
    fun `missing room shows error`() {
        repo.roomsResult = Result.failure(RuntimeException("not found"))

        assertEquals("Gagal memuat ruang: not found", viewModel("r9").uiState.value.error)
    }

    @Test
    fun `shows today's approved schedule on open`() {
        repo.schedules = mapOf(today to listOf(rapat))
        val vm = viewModel("r1")

        assertEquals(today, vm.uiState.value.date)
        assertEquals(listOf(rapat), vm.uiState.value.schedule)
    }

    @Test
    fun `picking another date loads that day's schedule`() {
        val nextMonday = LocalDate(2026, 11, 30)
        repo.schedules = mapOf(today to listOf(rapat), nextMonday to listOf(kuliah))
        val vm = viewModel("r1")

        vm.onDateChange(nextMonday)

        assertEquals(listOf(kuliah), vm.uiState.value.schedule)
        assertEquals("r1" to nextMonday, repo.scheduleRequests.last())
    }
}
