package com.example.ruka.feature.booking.data.repository

import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

interface BookingRepository {
    suspend fun getRoom(roomId: String): Result<RoomSummary>

    /** Start/end of approved bookings for [roomId] on [date]; those slots can't be picked. */
    suspend fun getTakenTimes(roomId: String, date: LocalDate): Result<List<Pair<LocalTime, LocalTime>>>
    suspend fun createBooking(booking: NewBooking): Result<Unit>
    suspend fun getMyBookings(): Result<List<Booking>>
    suspend fun getAllBookings(): Result<List<Booking>>
    /** Fails with [ScheduleConflictException] when approving overlaps another approved booking. */
    suspend fun review(bookingId: String, status: BookingStatus, note: String?): Result<Unit>
}

class ScheduleConflictException : Exception("Booking overlaps an approved booking")
