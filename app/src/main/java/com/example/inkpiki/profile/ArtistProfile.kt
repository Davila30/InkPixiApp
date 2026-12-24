package com.example.inkpiki.profile

import com.example.inkpiki.artDetails.Artwork

// Solo los campos que devuelve GET /api/users/me.
data class ArtistProfile(
    val fullName: String,
    val username: String,
    val location: String?,
    val bio: String?,
    val portfolioTitle: String?,
    val avatarUrl: String?
)

data class MyProfile(
    val profile: ArtistProfile,
    val artworks: List<Artwork>
)

enum class ProfileError {
    SESSION_REQUIRED,
    NOT_FOUND,
    NETWORK,
    UNEXPECTED
}

class ProfileLoadException(val reason: ProfileError) : Exception()
