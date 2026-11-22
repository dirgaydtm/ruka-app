package com.example.ruka.core.session

import kotlinx.coroutines.flow.Flow

enum class Role { MAHASISWA, PENGELOLA }

sealed interface AuthStatus {
    data object Loading : AuthStatus
    data object SignedOut : AuthStatus
    data class SignedIn(val userId: String) : AuthStatus
}

interface SessionRepository {
    val authStatus: Flow<AuthStatus>
    suspend fun getRole(userId: String): Result<Role>
    suspend fun signOut(): Result<Unit>
}
