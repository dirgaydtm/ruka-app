package com.example.ruka.feature.booking

import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary
import com.example.ruka.feature.booking.data.repository.BookingRepository

class FakeBookingRepository : BookingRepository {
    var room = RoomSummary("r1", "Lab Komputer 2", "Gedung C")
    var createResult: Result<Unit> = Result.success(Unit)
    val created = mutableListOf<NewBooking>()
    var bookings: Result<List<Booking>> = Result.success(emptyList())
    var reviewResult: Result<Unit> = Result.success(Unit)
    val reviews = mutableListOf<Triple<String, BookingStatus, String?>>()

    override suspend fun getRoom(roomId: String) = Result.success(room)
    override suspend fun createBooking(booking: NewBooking): Result<Unit> {
        created += booking
        return createResult
    }
    override suspend fun getMyBookings() = bookings
    override suspend fun getAllBookings() = bookings
    override suspend fun review(bookingId: String, status: BookingStatus, note: String?): Result<Unit> {
        reviews += Triple(bookingId, status, note)
        return reviewResult
    }
}
