package com.example.ruka.feature.auth

import com.example.ruka.feature.auth.data.repository.AuthRepository

class FakeAuthRepository : AuthRepository {
    var signInResult: Result<Unit> = Result.success(Unit)
    val signInCalls = mutableListOf<Pair<String, String>>()

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        signInCalls += email to password
        return signInResult
    }
}
