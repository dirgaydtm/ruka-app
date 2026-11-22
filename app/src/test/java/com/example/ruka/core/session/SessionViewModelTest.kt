package com.example.ruka.core.session

import com.example.ruka.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SessionViewModelTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private class FakeSessionRepository : SessionRepository {
        override val authStatus = MutableStateFlow<AuthStatus>(AuthStatus.Loading)
        var roleResult: Result<Role> = Result.success(Role.MAHASISWA)
        var signOutCalls = 0

        override suspend fun getRole(userId: String) = roleResult
        override suspend fun signOut(): Result<Unit> {
            signOutCalls++
            authStatus.value = AuthStatus.SignedOut
            return Result.success(Unit)
        }
    }

    private val repo = FakeSessionRepository()
    // Lazy: init collects on Dispatchers.Main, which the rule only swaps once the test starts.
    private val vm by lazy { SessionViewModel(repo) }

    @Test
    fun `stays loading while auth is initializing`() {
        assertEquals(SessionUiState.Loading, vm.uiState.value)
    }

    @Test
    fun `signed in user gets role from profile`() {
        repo.roleResult = Result.success(Role.PENGELOLA)
        repo.authStatus.value = AuthStatus.SignedIn("user-1")

        assertEquals(SessionUiState.SignedIn("user-1", Role.PENGELOLA), vm.uiState.value)
    }

    @Test
    fun `no session shows login`() {
        repo.authStatus.value = AuthStatus.SignedOut

        assertEquals(SessionUiState.SignedOut, vm.uiState.value)
    }

    @Test
    fun `role fetch failure can be retried`() {
        repo.roleResult = Result.failure(RuntimeException("timeout"))
        repo.authStatus.value = AuthStatus.SignedIn("user-1")
        assertTrue(vm.uiState.value is SessionUiState.Error)

        repo.roleResult = Result.success(Role.MAHASISWA)
        vm.retry()

        assertEquals(SessionUiState.SignedIn("user-1", Role.MAHASISWA), vm.uiState.value)
    }

    @Test
    fun `sign out returns to login`() {
        repo.authStatus.value = AuthStatus.SignedIn("user-1")
        vm.signOut()

        assertEquals(1, repo.signOutCalls)
        assertEquals(SessionUiState.SignedOut, vm.uiState.value)
    }
}
