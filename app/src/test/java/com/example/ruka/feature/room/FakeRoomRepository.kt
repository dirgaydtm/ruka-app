package com.example.ruka.feature.room

import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.model.RoomSchedule
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import com.example.ruka.feature.room.data.repository.RoomRepository

val gkm31 = Room("r1", "GKM 3.1", "Gedung Karya Mahasiswa", 30, "Proyektor")
val gkm1 = Room("r2", "GKM 1", "Gedung Karya Mahasiswa", 40)
val gkm42 = Room("r3", "GKM 4.2", "Gedung Karya Mahasiswa", 30)

class FakeRoomRepository : RoomRepository {
    var roomsResult: Result<List<Room>> = Result.success(listOf(gkm31, gkm1))

    val added = mutableListOf<Pair<NewRoom, ByteArray>>()
    var schedules: Map<LocalDate, List<RoomSchedule>> = emptyMap()
    val scheduleRequests = mutableListOf<Pair<String, LocalDate>>()
    var occupancy: Map<String, List<Pair<LocalTime, LocalTime>>> = emptyMap()

    override suspend fun getRooms() = roomsResult
    override suspend fun getRoom(roomId: String) = roomsResult.mapCatching { rooms -> rooms.first { it.id == roomId } }
    override suspend fun getSchedule(roomId: String, date: LocalDate): Result<List<RoomSchedule>> {
        scheduleRequests += roomId to date
        return Result.success(schedules[date].orEmpty())
    }
    override suspend fun getDayOccupancy(date: LocalDate) = Result.success(occupancy)
    override suspend fun addRoom(room: NewRoom, photo: ByteArray): Result<Unit> {
        added += room to photo
        return Result.success(Unit)
    }
}
