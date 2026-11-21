package com.example.ruka.feature.booking.data.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class BookingStatus {
    @SerialName("pending") PENDING,
    @SerialName("approved") APPROVED,
    @SerialName("rejected") REJECTED,
}

@Serializable
data class Booking(
    val id: String,
    @SerialName("room_id") val roomId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("booking_date") val date: LocalDate,
    @SerialName("start_time") val startTime: LocalTime,
    @SerialName("end_time") val endTime: LocalTime,
    val purpose: String,
    val status: BookingStatus,
    @SerialName("review_note") val reviewNote: String? = null,
    @SerialName("rooms") val room: RoomSummary? = null,
    @SerialName("profiles") val requester: Requester? = null,
)

@Serializable
data class NewBooking(
    @SerialName("room_id") val roomId: String,
    @SerialName("booking_date") val date: LocalDate,
    @SerialName("start_time") val startTime: LocalTime,
    @SerialName("end_time") val endTime: LocalTime,
    val purpose: String,
)

@Serializable
data class RoomSummary(
    val id: String? = null,
    val name: String,
    val building: String,
)

@Serializable
data class Requester(
    @SerialName("full_name") val fullName: String,
    val nim: String? = null,
)
