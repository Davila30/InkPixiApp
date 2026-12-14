package com.example.inkpiki.artDetails.data

import com.example.inkpiki.artDetails.Artwork
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

// Intermediario entre los ViewModel y la API.
// Pasa los datos de la API al modelo Artwork de la app y convierte los fallos en mensajes claros.
@Singleton
class ArtworkRepository @Inject constructor(
    private val api: ArtworkApiService
) {

    // Lista de obras. search y category son opcionales (null = sin filtro)
    suspend fun getArtworks(search: String? = null, category: String? = null): Result<List<Artwork>> {
        return try {
            val response = api.getArtworks(search = search, category = category)
            Result.success(response.data.map { it.toArtwork() })
        } catch (e: Exception) {
            Result.failure(Exception(errorMessage(e)))
        }
    }

    // Una obra por su id
    suspend fun getArtwork(id: String): Result<Artwork> {
        // Si el id no es un número la obra no puede existir
        val numericId = id.toIntOrNull() ?: return Result.failure(Exception("Obra no encontrada"))
        return try {
            Result.success(api.getArtwork(numericId).toArtwork())
        } catch (e: Exception) {
            Result.failure(Exception(errorMessage(e)))
        }
    }

    // Nombres de las categorías para el filtro
    suspend fun getCategories(): Result<List<String>> {
        return try {
            Result.success(api.getCategories().map { it.name })
        } catch (e: Exception) {
            Result.failure(Exception(errorMessage(e)))
        }
    }

    // Elige el mensaje según el tipo de fallo: 404, otro error del servidor o sin conexión
    private fun errorMessage(e: Exception): String {
        return when {
            e is HttpException && e.code() == 404 -> "Obra no encontrada"
            e is HttpException -> "Error del servidor (${e.code()})"
            e is IOException -> "No se pudo conectar con el servidor"
            else -> "Error inesperado"
        }
    }
}

// Convierte la obra de la API en el modelo que usan las pantallas
fun ArtworkDto.toArtwork(): Artwork {
    return Artwork(
        id = id.toString(),
        title = title,
        description = description ?: "",
        authorName = author ?: "Autor desconocido",
        imageUrl = imageUrl,
        // La pantalla enseña una sola categoría: la primera
        category = categories?.firstOrNull() ?: "Sin categoría"
    )
}
