package com.example.ruka.feature.auth.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseAuthRepository(private val client: SupabaseClient) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        try {
            client.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        } catch (e: AuthRestException) {
            throw if (e.errorCode == AuthErrorCode.InvalidCredentials) InvalidCredentialsException() else e
        }
    }

    // Profile row is created by the on_auth_user_created trigger from this metadata.
    override suspend fun signUp(fullName: String, nim: String, email: String, password: String): Result<Boolean> = runCatching {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject {
                put("full_name", fullName)
                put("nim", nim)
            }
        }
        client.auth.currentSessionOrNull() != null
    }
}
