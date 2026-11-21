package com.example.ruka.feature.auth

import com.example.ruka.core.testing.MainDispatcherRule
import com.example.ruka.feature.auth.data.repository.InvalidCredentialsException
import com.example.ruka.feature.auth.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repo = FakeAuthRepository()
    private val vm = LoginViewModel(repo)

    @Test
    fun `blank email shows error and does not call server`() {
        vm.onPasswordChange("rahasia123")
        vm.submit()

        assertEquals("Email wajib diisi", vm.uiState.value.error)
        assertTrue(repo.signInCalls.isEmpty())
    }

    @Test
    fun `valid credentials sign in with trimmed email`() {
        vm.onEmailChange("  budi@kampus.ac.id ")
        vm.onPasswordChange("rahasia123")
        vm.submit()

        assertEquals(listOf("budi@kampus.ac.id" to "rahasia123"), repo.signInCalls)
        assertTrue(vm.uiState.value.isSuccess)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `server failure shows friendly message and stops loading`() {
        repo.signInResult = Result.failure(InvalidCredentialsException())
        vm.onEmailChange("budi@kampus.ac.id")
        vm.onPasswordChange("salah")
        vm.submit()

        val state = vm.uiState.value
        assertEquals("Email atau password salah", state.error)
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
    }
}
