package com.example.ruka.core.data

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType

/** Shared by room, report and profile uploads. Buckets are public, so the public URL is stored in the row. */
class StorageRepository(private val client: SupabaseClient) {
    suspend fun uploadJpeg(bucket: String, path: String, bytes: ByteArray, upsert: Boolean = false): String {
        val api = client.storage.from(bucket)
        api.upload(path, bytes) {
            contentType = ContentType.Image.JPEG
            this.upsert = upsert
        }
        return api.publicUrl(path)
    }
}
