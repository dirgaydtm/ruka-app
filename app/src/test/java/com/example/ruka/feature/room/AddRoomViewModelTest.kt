package com.example.ruka.feature.room

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.viewmodel.AddRoomViewModel
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AddRoomViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeRoomRepository()
    private val vm = AddRoomViewModel(repo)
    private val photo = byteArrayOf(1, 2, 3)

    private fun fillValidForm() {
        vm.onNameChange(" GKM 4.3 ")
        vm.onBuildingChange("Gedung Karya Mahasiswa")
        vm.onCapacityChange("40")
        vm.onFacilitiesChange("  ")
        vm.onPhotoPicked(photo)
    }

    @Test
    fun `capacity must be a positive number`() {
        fillValidForm()
        vm.onCapacityChange("0")
        vm.submit()

        assertEquals("Kapasitas harus angka lebih dari 0", vm.uiState.value.error)
        assertTrue(repo.added.isEmpty())
    }

    @Test
    fun `photo is required`() {
        vm.onNameChange("GKM 4.3")
        vm.onBuildingChange("Gedung Karya Mahasiswa")
        vm.onCapacityChange("40")
        vm.submit()

        assertEquals("Foto ruang wajib diunggah", vm.uiState.value.error)
    }

    @Test
    fun `valid room is saved with photo and blank facilities as null`() {
        fillValidForm()
        vm.submit()

        val (room, savedPhoto) = repo.added.single()
        assertEquals(NewRoom("GKM 4.3", "Gedung Karya Mahasiswa", 40, null), room)
        assertArrayEquals(photo, savedPhoto)
        assertTrue(vm.uiState.value.isSaved)
    }
}
