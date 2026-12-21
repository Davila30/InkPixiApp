package com.example.inkpiki.profile

import com.example.inkpiki.artDetails.Artwork

// Datos del artista que se muestran en la cabecera del perfil (vienen de GET /api/users/me).
// Mezcla campos de User (nombre, username, ubicación, avatar) y de Portfolio (título y bio).
data class ArtistProfile(
    val fullName: String,
    val username: String,
    val location: String?,
    // Descripción del portfolio: es la biografía. null si el usuario no tiene portfolio
    val bio: String?,
    val portfolioTitle: String?,
    val avatarUrl: String?,
    val isOpenToWork: Boolean = false,
    val tags: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val website: String = ""
)

// El perfil del usuario con la sesión iniciada y sus obras
data class MyProfile(
    val profile: ArtistProfile,
    val artworks: List<Artwork>
)
