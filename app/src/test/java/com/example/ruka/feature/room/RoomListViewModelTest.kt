package com.example.ruka.feature.room

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.room.viewmodel.RoomListViewModel
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class RoomListViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeRoomRepository()

    @Test
    fun `loads rooms on start`() {
        val vm = RoomListViewModel(repo, now = { LocalDateTime(2026, 12, 7, 6, 0) })

        assertEquals(listOf(gkm31, gkm1), vm.uiState.value.rooms)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `failure shows error, retry clears it`() {
        repo.roomsResult = Result.failure(RuntimeException("offline"))
        val vm = RoomListViewModel(repo, now = { LocalDateTime(2026, 12, 7, 6, 0) })
        assertEquals("Gagal memuat ruang: offline", vm.uiState.value.error)

        repo.roomsResult = Result.success(listOf(gkm1))
        vm.loadRooms()

        assertNull(vm.uiState.value.error)
        assertEquals(listOf(gkm1), vm.uiState.value.rooms)
    }

    @Test
    fun `rooms are grouped by floor, lowest first`() {
        repo.roomsResult = Result.success(listOf(gkm42, gkm31, gkm1))
        val vm = RoomListViewModel(repo, now = { LocalDateTime(2026, 12, 7, 6, 0) })

        assertEquals(listOf(1 to listOf(gkm1), 3 to listOf(gkm31), 4 to listOf(gkm42)), vm.uiState.value.floors)
    }

    @Test
    fun `shows which hours each room is used today`() {
        repo.occupancy = mapOf("r1" to listOf(LocalTime(9, 0) to LocalTime(11, 0)))
        val vm = RoomListViewModel(repo, now = { LocalDateTime(2026, 12, 7, 6, 0) })

        assertEquals(setOf(9, 10), vm.uiState.value.occupiedHours["r1"])
        assertEquals(null, vm.uiState.value.occupiedHours["r2"])
    }
}
