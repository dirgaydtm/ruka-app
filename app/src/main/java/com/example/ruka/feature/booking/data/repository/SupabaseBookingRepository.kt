package com.example.ruka.feature.booking.data.repository

import com.example.ruka.feature.booking.data.model.Booking
import com.example.ruka.feature.booking.data.model.BookingStatus
import com.example.ruka.feature.booking.data.model.NewBooking
import com.example.ruka.feature.booking.data.model.RoomSummary
import io.github.jan.supabase.SupabaseClient
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// bookings has two FKs to profiles (user_id, reviewed_by); name the one for the requester
// or PostgREST rejects the embed as ambiguous (PGRST201).
private val BOOKING_COLUMNS = Columns.raw("*, rooms(id, name, building), profiles!bookings_user_id_fkey(full_name, nim)")

// Postgres exclusion_violation, raised by the no-overlap constraint on approved bookings.
private const val EXCLUSION_VIOLATION = "23P01"

class SupabaseBookingRepository(private val client: SupabaseClient) : BookingRepository {
    override suspend fun getRoom(roomId: String): Result<RoomSummary> = runCatching {
        client.from("rooms").select(Columns.list("id", "name", "building")) {
            filter { eq("id", roomId) }
        }.decodeSingle<RoomSummary>()
    }

    override suspend fun getTakenTimes(roomId: String, date: LocalDate): Result<List<Pair<LocalTime, LocalTime>>> = runCatching {
        client.from("bookings").select(Columns.list("start_time", "end_time")) {
            filter {
                eq("room_id", roomId)
                eq("booking_date", date.toString())
                eq("status", "approved")
            }
        }.decodeList<TimeRow>().map { it.start to it.end }
    }

    override suspend fun createBooking(booking: NewBooking): Result<Unit> = runCatching {
        client.from("bookings").insert(booking)
    }

    override suspend fun getMyBookings(): Result<List<Booking>> = runCatching {
        val userId = client.auth.currentUserOrNull()?.id ?: error("Belum login")
        client.from("bookings").select(BOOKING_COLUMNS) {
            filter { eq("user_id", userId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Booking>()
    }

    override suspend fun getAllBookings(): Result<List<Booking>> = runCatching {
        client.from("bookings").select(BOOKING_COLUMNS) {
            order("created_at", Order.DESCENDING)
        }.decodeList<Booking>()
    }

    override suspend fun review(bookingId: String, status: BookingStatus, note: String?): Result<Unit> = runCatching {
        val reviewer = client.auth.currentUserOrNull()?.id ?: error("Belum login")
        try {
            client.from("bookings").update(buildJsonObject {
                put("status", status.name.lowercase())
                put("review_note", note)
                put("reviewed_by", reviewer)
            }) {
                filter { eq("id", bookingId) }
            }
        } catch (e: PostgrestRestException) {
            throw if (e.code == EXCLUSION_VIOLATION) ScheduleConflictException() else e
        }
    }
}

@Serializable
private data class TimeRow(
    @SerialName("start_time") val start: LocalTime,
    @SerialName("end_time") val end: LocalTime,
)
