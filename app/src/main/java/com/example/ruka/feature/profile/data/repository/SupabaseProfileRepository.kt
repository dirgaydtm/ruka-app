package com.example.ruka.feature.profile.data.repository

import com.example.ruka.core.data.StorageRepository
import com.example.ruka.feature.profile.data.model.Profile
import com.example.ruka.feature.profile.data.model.ProfileUpdate
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseProfileRepository(
    private val client: SupabaseClient,
    private val storage: StorageRepository = StorageRepository(client),
) : ProfileRepository {
    private fun userId() = client.auth.currentUserOrNull()?.id ?: error("Belum login")

    override suspend fun getProfile(): Result<Profile> = runCatching {
        client.from("profiles").select { filter { eq("id", userId()) } }.decodeSingle<Profile>()
    }

    override suspend fun getEmail(): String? = client.auth.currentUserOrNull()?.email

    override suspend fun updateProfile(update: ProfileUpdate): Result<Unit> = runCatching {
        client.from("profiles").update(update) { filter { eq("id", userId()) } }
    }

    override suspend fun uploadAvatar(photo: ByteArray): Result<String> = runCatching {
        val id = userId()
        val baseUrl = storage.uploadJpeg("avatars", "$id/avatar.jpg", photo, upsert = true)
        // Same path every time, so bust Coil/CDN caches with a version query.
        val url = "$baseUrl?t=${System.currentTimeMillis()}"
        client.from("profiles").update(buildJsonObject { put("avatar_url", url) }) { filter { eq("id", id) } }
        url
    }
}
