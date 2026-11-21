package com.example.ruka.feature.auth

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.auth.viewmodel.RegisterResult
import com.example.ruka.feature.auth.viewmodel.RegisterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RegisterViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeAuthRepository()
    private val vm = RegisterViewModel(repo)

    private fun fillValidForm() {
        vm.onFullNameChange(" Budi Santoso ")
        vm.onNimChange("2210511001")
        vm.onEmailChange("budi@kampus.ac.id")
        vm.onPasswordChange("rahasia123")
        vm.onConfirmPasswordChange("rahasia123")
    }

    @Test
    fun `password confirmation must match`() {
        fillValidForm()
        vm.onConfirmPasswordChange("rahasia124")
        vm.submit()

        assertEquals("Konfirmasi password tidak sama", vm.uiState.value.error)
        assertTrue(repo.signUpCalls.isEmpty())
    }

    @Test
    fun `password shorter than 6 characters is rejected`() {
        fillValidForm()
        vm.onPasswordChange("12345")
        vm.onConfirmPasswordChange("12345")
        vm.submit()

        assertEquals("Password minimal 6 karakter", vm.uiState.value.error)
    }

    @Test
    fun `nim must be digits only`() {
        fillValidForm()
        vm.onNimChange("22A0511")
        vm.submit()

        assertEquals("NIM hanya boleh angka", vm.uiState.value.error)
    }

    @Test
    fun `sign up sends trimmed name and nim, then goes home when session exists`() {
        repo.signUpHasSession = true
        fillValidForm()
        vm.submit()

        assertEquals(listOf(FakeAuthRepository.SignUp("Budi Santoso", "2210511001", "budi@kampus.ac.id", "rahasia123")), repo.signUpCalls)
        assertEquals(RegisterResult.SignedIn, vm.uiState.value.result)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `sign up without session asks user to log in`() {
        repo.signUpHasSession = false
        fillValidForm()
        vm.submit()

        assertEquals(RegisterResult.NeedsLogin, vm.uiState.value.result)
    }
}
