package com.example.ruka.feature.room

import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.model.RoomSchedule
import kotlinx.datetime.LocalDate
import com.example.ruka.feature.room.data.repository.RoomRepository

val labKomputer = Room("r1", "Lab Komputer 2", "Gedung C", 40, "PC, Proyektor")
val ruangRapat = Room("r2", "Ruang Rapat A", "Rektorat", 12)

class FakeRoomRepository : RoomRepository {
    var roomsResult: Result<List<Room>> = Result.success(listOf(labKomputer, ruangRapat))

    val added = mutableListOf<Pair<NewRoom, ByteArray>>()
    var schedules: Map<LocalDate, List<RoomSchedule>> = emptyMap()
    val scheduleRequests = mutableListOf<Pair<String, LocalDate>>()

    override suspend fun getRooms() = roomsResult
    override suspend fun getRoom(roomId: String) = roomsResult.mapCatching { rooms -> rooms.first { it.id == roomId } }
    override suspend fun getSchedule(roomId: String, date: LocalDate): Result<List<RoomSchedule>> {
        scheduleRequests += roomId to date
        return Result.success(schedules[date].orEmpty())
    }
    override suspend fun addRoom(room: NewRoom, photo: ByteArray): Result<Unit> {
        added += room to photo
        return Result.success(Unit)
    }
}
