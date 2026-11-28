package com.example.ruka.feature.room.data.repository

import com.example.ruka.core.data.StorageRepository
import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.model.RoomSchedule
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabaseRoomRepository(
    private val client: SupabaseClient,
    private val storage: StorageRepository = StorageRepository(client),
) : RoomRepository {
    override suspend fun getRooms(): Result<List<Room>> = runCatching {
        client.from("rooms").select { order("name", Order.ASCENDING) }.decodeList<Room>()
    }

    override suspend fun getRoom(roomId: String): Result<Room> = runCatching {
        client.from("rooms").select { filter { eq("id", roomId) } }.decodeSingle<Room>()
    }

    override suspend fun getSchedule(roomId: String, date: LocalDate): Result<List<RoomSchedule>> = runCatching {
        client.from("bookings").select(Columns.list("start_time", "end_time", "purpose")) {
            filter {
                eq("room_id", roomId)
                eq("booking_date", date.toString())
                eq("status", "approved")
            }
            order("start_time", Order.ASCENDING)
        }.decodeList<RoomSchedule>()
    }

    override suspend fun addRoom(room: NewRoom, photo: ByteArray): Result<Unit> = runCatching {
        val created = client.from("rooms")
            .insert(room.copy(createdBy = client.auth.currentUserOrNull()?.id)) { select() }
            .decodeSingle<Room>()
        // Path needs the generated id, so upload happens after insert.
        val url = storage.uploadJpeg("room-photos", "${created.id}/${System.currentTimeMillis()}.jpg", photo)
        client.from("rooms").update(buildJsonObject { put("photo_url", url) }) {
            filter { eq("id", created.id) }
        }
    }
}
