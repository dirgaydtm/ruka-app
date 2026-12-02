package com.example.ruka.feature.profile.data.repository

import com.example.ruka.feature.profile.data.model.Profile
import com.example.ruka.feature.profile.data.model.ProfileUpdate
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class SupabaseProfileRepository(private val client: SupabaseClient) : ProfileRepository {
    private fun userId() = client.auth.currentUserOrNull()?.id ?: error("Belum login")

    override suspend fun getProfile(): Result<Profile> = runCatching {
        client.from("profiles").select { filter { eq("id", userId()) } }.decodeSingle<Profile>()
    }

    override suspend fun getEmail(): String? = client.auth.currentUserOrNull()?.email

    override suspend fun updateProfile(update: ProfileUpdate): Result<Unit> = runCatching {
        client.from("profiles").update(update) { filter { eq("id", userId()) } }
    }
}
