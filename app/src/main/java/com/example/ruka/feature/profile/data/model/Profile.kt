package com.example.ruka.feature.profile.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val nim: String? = null,
    val role: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)

@Serializable
data class ProfileUpdate(
    @SerialName("full_name") val fullName: String,
    val nim: String?,
)
