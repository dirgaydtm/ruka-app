package com.example.ruka.feature.report

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.report.data.model.NewReport
import com.example.ruka.feature.report.viewmodel.ReportFormViewModel
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReportFormViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeReportRepository()
    private val vm by lazy { ReportFormViewModel(repo) }

    private fun fillValidForm() {
        vm.onRoomSelect("r2")
        vm.onTitleChange(" AC mati ")
        vm.onDescriptionChange("AC tidak dingin sejak pagi ")
    }

    @Test
    fun `room choices come from rooms table`() {
        assertEquals(listOf(labKomputer, ruangRapat), vm.uiState.value.rooms)
    }

    @Test
    fun `room must be picked`() {
        vm.onTitleChange("AC mati")
        vm.onDescriptionChange("AC tidak dingin sejak pagi")
        vm.submit()

        assertEquals("Pilih ruang dulu", vm.uiState.value.error)
        assertTrue(repo.created.isEmpty())
    }

    @Test
    fun `description needs at least 10 characters`() {
        fillValidForm()
        vm.onDescriptionChange("rusak")
        vm.submit()

        assertEquals("Deskripsi minimal 10 karakter", vm.uiState.value.error)
    }

    @Test
    fun `valid report is sent trimmed`() {
        fillValidForm()
        vm.submit()

        assertEquals(listOf(NewReport("r2", "AC mati", "AC tidak dingin sejak pagi")), repo.created)
        assertTrue(vm.uiState.value.isSubmitted)
    }

    @Test
    fun `photo is optional`() {
        fillValidForm()
        vm.submit()

        assertNull(repo.photos.single())
    }

    @Test
    fun `picked photo is sent with the report`() {
        val photo = byteArrayOf(7, 7)
        fillValidForm()
        vm.onPhotoPicked(photo)
        vm.submit()

        assertArrayEquals(photo, repo.photos.single())
    }
}
