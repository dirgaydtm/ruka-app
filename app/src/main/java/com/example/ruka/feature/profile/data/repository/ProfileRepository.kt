package com.example.ruka.feature.profile.data.repository

import com.example.ruka.feature.profile.data.model.Profile
import com.example.ruka.feature.profile.data.model.ProfileUpdate

interface ProfileRepository {
    suspend fun getProfile(): Result<Profile>
    suspend fun getEmail(): String?
    suspend fun updateProfile(update: ProfileUpdate): Result<Unit>
}
