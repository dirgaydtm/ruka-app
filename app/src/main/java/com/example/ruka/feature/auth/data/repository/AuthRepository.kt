package com.example.ruka.feature.auth.data.repository

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<Unit>
}

class InvalidCredentialsException : Exception("Invalid login credentials")
