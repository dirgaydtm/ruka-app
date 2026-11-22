package com.example.ruka.core.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

@Serializable
private data class RoleRow(val role: String)

class SupabaseSessionRepository(private val client: SupabaseClient) : SessionRepository {
    override val authStatus: Flow<AuthStatus> = client.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Initializing -> AuthStatus.Loading
            is SessionStatus.NotAuthenticated -> AuthStatus.SignedOut
            // RefreshFailure keeps the stored session (e.g. offline), so the user stays signed in.
            else -> client.auth.currentUserOrNull()?.id?.let(AuthStatus::SignedIn) ?: AuthStatus.SignedOut
        }
    }.distinctUntilChanged()

    override suspend fun getRole(userId: String): Result<Role> = runCatching {
        val row = client.from("profiles").select(Columns.list("role")) {
            filter { eq("id", userId) }
        }.decodeSingle<RoleRow>()
        if (row.role == "pengelola") Role.PENGELOLA else Role.MAHASISWA
    }

    override suspend fun signOut(): Result<Unit> = runCatching { client.auth.signOut() }
}
