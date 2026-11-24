package com.example.ruka.feature.room

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.room.viewmodel.RoomListViewModel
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
        val vm = RoomListViewModel(repo)

        assertEquals(listOf(labKomputer, ruangRapat), vm.uiState.value.rooms)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `failure shows error, retry clears it`() {
        repo.roomsResult = Result.failure(RuntimeException("offline"))
        val vm = RoomListViewModel(repo)
        assertEquals("Gagal memuat ruang: offline", vm.uiState.value.error)

        repo.roomsResult = Result.success(listOf(ruangRapat))
        vm.loadRooms()

        assertNull(vm.uiState.value.error)
        assertEquals(listOf(ruangRapat), vm.uiState.value.rooms)
    }
}
