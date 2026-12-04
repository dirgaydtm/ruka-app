package com.example.ruka.feature.report.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class ReportStatus {
    @SerialName("open") OPEN,
    @SerialName("in_progress") IN_PROGRESS,
    @SerialName("resolved") RESOLVED,
}

val ReportStatus.label: String
    get() = when (this) {
        ReportStatus.OPEN -> "Terbuka"
        ReportStatus.IN_PROGRESS -> "Diproses"
        ReportStatus.RESOLVED -> "Selesai"
    }

@Serializable
data class Report(
    val id: String,
    @SerialName("room_id") val roomId: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String,
    @SerialName("photo_url") val photoUrl: String? = null,
    val status: ReportStatus,
    @SerialName("created_at") val createdAt: String,
    @SerialName("rooms") val room: RoomSummary? = null,
    @SerialName("profiles") val reporter: Reporter? = null,
)

@Serializable
data class NewReport(
    @SerialName("room_id") val roomId: String,
    val title: String,
    val description: String,
    @SerialName("photo_url") val photoUrl: String? = null,
)

@Serializable
data class RoomSummary(
    val id: String,
    val name: String,
    val building: String,
)

@Serializable
data class Reporter(
    @SerialName("full_name") val fullName: String,
    val nim: String? = null,
)
