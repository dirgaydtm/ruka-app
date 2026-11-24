package com.example.ruka.feature.room

import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.repository.RoomRepository

val labKomputer = Room("r1", "Lab Komputer 2", "Gedung C", 40, "PC, Proyektor")
val ruangRapat = Room("r2", "Ruang Rapat A", "Rektorat", 12)

class FakeRoomRepository : RoomRepository {
    var roomsResult: Result<List<Room>> = Result.success(listOf(labKomputer, ruangRapat))

    override suspend fun getRooms() = roomsResult
}
