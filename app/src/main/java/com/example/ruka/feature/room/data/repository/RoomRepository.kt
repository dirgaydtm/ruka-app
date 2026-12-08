package com.example.ruka.feature.room.data.repository

import com.example.ruka.feature.room.data.model.NewRoom
import com.example.ruka.feature.room.data.model.Room
import com.example.ruka.feature.room.data.model.RoomSchedule
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

interface RoomRepository {
    suspend fun getRooms(): Result<List<Room>>
    suspend fun getRoom(roomId: String): Result<Room>

    /** Approved bookings of [roomId] on [date], earliest first. */
    suspend fun getSchedule(roomId: String, date: LocalDate): Result<List<RoomSchedule>>

    /** Approved booking times on [date] for every room, keyed by room id. */
    suspend fun getDayOccupancy(date: LocalDate): Result<Map<String, List<Pair<LocalTime, LocalTime>>>>

    /** Inserts the room, then uploads [photo] to room-photos and stores its URL. */
    suspend fun addRoom(room: NewRoom, photo: ByteArray): Result<Unit>
}
