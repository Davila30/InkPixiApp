package com.example.inkpiki.artDetails.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Rutas del backend para las obras y las categorías (ver docs/api-contract.md del backend).
// Si un parámetro es null, Retrofit no lo manda.
interface ArtworkApiService {

    // Lista de obras por páginas, con búsqueda y filtro por categoría
    @GET("api/artworks")
    suspend fun getArtworks(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): ArtworkPageDto

    // Una sola obra por su id
    @GET("api/artworks/{id}")
    suspend fun getArtwork(@Path("id") id: Int): ArtworkDto

    // Todas las categorías
    @GET("api/categories")
    suspend fun getCategories(): List<CategoryDto>
}

// Lo que devuelve GET /api/artworks
data class ArtworkPageDto(
    val data: List<ArtworkDto>,
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)

// Una obra tal y como la manda la API (ver docs/api-contract.md del backend)
data class ArtworkDto(
    val id: Int,
    val title: String,
    val description: String?,
    val imageUrl: String?,
    val price: Double?,
    val authorId: Int,
    val author: String?,
    val categories: List<String>?,
    val likes: Int
)

// Una categoría de GET /api/categories
data class CategoryDto(
    val id: Int,
    val name: String
)
