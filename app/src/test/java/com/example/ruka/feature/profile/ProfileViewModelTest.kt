package com.example.ruka.feature.profile

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.profile.data.model.ProfileUpdate
import com.example.ruka.feature.profile.viewmodel.ProfileViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeProfileRepository()
    private val vm by lazy { ProfileViewModel(repo) }

    @Test
    fun `form starts with saved profile`() {
        val state = vm.uiState.value
        assertEquals("Budi Santoso", state.fullName)
        assertEquals("2210511001", state.nim)
        assertEquals("budi@kampus.ac.id", state.email)
    }

    @Test
    fun `nim must stay numeric`() {
        vm.onNimChange("22-105")
        vm.save()

        assertEquals("NIM hanya boleh angka", vm.uiState.value.message)
        assertTrue(repo.updates.isEmpty())
    }

    @Test
    fun `save sends trimmed name and blank nim as null`() {
        vm.onFullNameChange(" Budi S. ")
        vm.onNimChange(" ")
        vm.save()

        assertEquals(listOf(ProfileUpdate("Budi S.", null)), repo.updates)
        assertEquals("Profil disimpan", vm.uiState.value.message)
        assertEquals("Budi S.", vm.uiState.value.profile?.fullName)
    }

    @Test
    fun `picked avatar is uploaded and shown`() {
        val photo = byteArrayOf(4, 2)
        vm.onAvatarPicked(photo)

        assertEquals(listOf(photo), repo.avatars)
        assertEquals("https://cdn.test/avatars/u1/avatar.jpg?t=1", vm.uiState.value.profile?.avatarUrl)
        assertEquals("Foto profil diperbarui", vm.uiState.value.message)
    }
}
