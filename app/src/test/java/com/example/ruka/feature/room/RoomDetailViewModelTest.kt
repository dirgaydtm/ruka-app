package com.example.ruka.feature.room

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.room.viewmodel.RoomDetailViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RoomDetailViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeRoomRepository()

    @Test
    fun `loads the selected room`() {
        val vm = RoomDetailViewModel("r2", repo)

        assertEquals(ruangRapat, vm.uiState.value.room)
    }

    @Test
    fun `missing room shows error`() {
        repo.roomsResult = Result.failure(RuntimeException("not found"))
        val vm = RoomDetailViewModel("r9", repo)

        assertEquals("Gagal memuat ruang: not found", vm.uiState.value.error)
    }
}
