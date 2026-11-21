package com.example.ruka.feature.booking.data.repository

import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary

interface BookingRepository {
    suspend fun getRoom(roomId: String): Result<RoomSummary>
    suspend fun createBooking(booking: NewBooking): Result<Unit>
    suspend fun getMyBookings(): Result<List<Booking>>
    suspend fun getAllBookings(): Result<List<Booking>>
    /** Fails with [ScheduleConflictException] when approving overlaps another approved booking. */
    suspend fun review(bookingId: String, status: BookingStatus, note: String?): Result<Unit>
}

class ScheduleConflictException : Exception("Booking overlaps an approved booking")
