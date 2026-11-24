package com.example.ruka.feature.room.data.repository

import com.example.ruka.feature.room.data.model.Room

interface RoomRepository {
    suspend fun getRooms(): Result<List<Room>>
}
