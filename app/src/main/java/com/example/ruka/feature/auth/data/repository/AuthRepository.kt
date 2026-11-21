package com.example.ruka.feature.auth.data.repository

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<Unit>

    /** Returns true when Supabase already opened a session (email confirmation off). */
    suspend fun signUp(fullName: String, nim: String, email: String, password: String): Result<Boolean>
}

class InvalidCredentialsException : Exception("Invalid login credentials")
