package com.example.ruka.feature.room.data.repository

import com.example.ruka.feature.room.data.model.Room
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class SupabaseRoomRepository(private val client: SupabaseClient) : RoomRepository {
    override suspend fun getRooms(): Result<List<Room>> = runCatching {
        client.from("rooms").select { order("name", Order.ASCENDING) }.decodeList<Room>()
    }
}
