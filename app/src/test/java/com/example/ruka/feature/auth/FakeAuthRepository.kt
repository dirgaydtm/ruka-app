package com.example.ruka.feature.auth

import com.example.ruka.feature.auth.data.repository.AuthRepository

class FakeAuthRepository : AuthRepository {
    data class SignUp(val fullName: String, val nim: String, val email: String, val password: String)

    var signInResult: Result<Unit> = Result.success(Unit)
    val signInCalls = mutableListOf<Pair<String, String>>()
    var signUpHasSession = true
    val signUpCalls = mutableListOf<SignUp>()

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        signInCalls += email to password
        return signInResult
    }

    override suspend fun signUp(fullName: String, nim: String, email: String, password: String): Result<Boolean> {
        signUpCalls += SignUp(fullName, nim, email, password)
        return Result.success(signUpHasSession)
    }
}
