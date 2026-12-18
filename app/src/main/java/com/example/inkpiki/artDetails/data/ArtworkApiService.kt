package com.example.inkpiki.artDetails.data

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

// Rutas del backend para las obras, las categorías y el perfil (ver docs/api-contract.md del backend).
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

    // Publicar una obra (necesita token). multipart/form-data con title, description,
    // categories (un campo por categoría) y el archivo en el campo "image".
    // Las partes se montan en ArtworkRepository y Retrofit pone el Content-Type del cuerpo.
    @Multipart
    @POST("api/artworks")
    suspend fun createArtwork(@Part parts: List<MultipartBody.Part>): ArtworkDto

    // Editar una obra (solo su autor). Mismo formato; solo cambia lo que se envía
    // y, si no se manda "image", se conserva la imagen actual
    @Multipart
    @PUT("api/artworks/{id}")
    suspend fun updateArtwork(
        @Path("id") id: Int,
        @Part parts: List<MultipartBody.Part>
    ): ArtworkDto

    // Borrar una obra (solo su autor). Responde 204 sin cuerpo
    @DELETE("api/artworks/{id}")
    suspend fun deleteArtwork(@Path("id") id: Int): Response<Unit>

    // Perfil del usuario con la sesión iniciada, con su portfolio y sus obras
    @GET("api/users/me")
    suspend fun getMyProfile(): MeDto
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

// Lo que devuelve GET /api/users/me
data class MeDto(
    val id: Int,
    val email: String?,
    val username: String,
    val fullName: String?,
    val avatarUrl: String?,
    val location: String?,
    // null si el usuario no tiene portfolio (los registrados desde la app no lo tienen todavía)
    val portfolio: PortfolioDto?,
    val artworks: List<ArtworkDto>?
)

data class PortfolioDto(
    val title: String?,
    val description: String?
)
