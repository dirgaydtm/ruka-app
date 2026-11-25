package com.example.ruka.feature.room.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Room(
    val id: String,
    val name: String,
    val building: String,
    val capacity: Int,
    val facilities: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
)

@Serializable
data class NewRoom(
    val name: String,
    val building: String,
    val capacity: Int,
    val facilities: String?,
    @SerialName("created_by") val createdBy: String? = null,
)
