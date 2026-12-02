package com.example.ruka.feature.profile

import com.example.ruka.feature.profile.data.model.Profile
import com.example.ruka.feature.profile.data.model.ProfileUpdate
import com.example.ruka.feature.profile.data.repository.ProfileRepository

val budi = Profile("u1", "Budi Santoso", "2210511001", "mahasiswa")

class FakeProfileRepository : ProfileRepository {
    var profile: Result<Profile> = Result.success(budi)
    val updates = mutableListOf<ProfileUpdate>()
    val avatars = mutableListOf<ByteArray>()

    override suspend fun getProfile() = profile
    override suspend fun getEmail() = "budi@kampus.ac.id"
    override suspend fun updateProfile(update: ProfileUpdate): Result<Unit> {
        updates += update
        return Result.success(Unit)
    }
    override suspend fun uploadAvatar(photo: ByteArray): Result<String> {
        avatars += photo
        return Result.success("https://cdn.test/avatars/u1/avatar.jpg?t=1")
    }
}
