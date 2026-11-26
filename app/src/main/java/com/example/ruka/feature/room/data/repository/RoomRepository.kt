package com.example.ruka.feature.room.data.repository

import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.model.Room

interface RoomRepository {
    suspend fun getRooms(): Result<List<Room>>
    suspend fun getRoom(roomId: String): Result<Room>

    /** Inserts the room, then uploads [photo] to room-photos and stores its URL. */
    suspend fun addRoom(room: NewRoom, photo: ByteArray): Result<Unit>
}
