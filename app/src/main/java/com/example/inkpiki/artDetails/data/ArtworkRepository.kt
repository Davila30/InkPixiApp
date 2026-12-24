package com.example.inkpiki.artDetails.data

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.LocalizedException
import android.database.sqlite.SQLiteException
import com.example.inkpiki.artDetails.Artwork
import com.example.inkpiki.core.database.CachedCategory
import com.example.inkpiki.core.database.CategoryDao
import com.example.inkpiki.features.auth.data.repository.AuthRepository
import com.example.inkpiki.profile.ArtistProfile
import com.example.inkpiki.profile.MyProfile
import com.example.inkpiki.profile.ProfileError
import com.example.inkpiki.profile.ProfileLoadException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

// Imagen ya preparada para subir: sus bytes, su tipo (image/jpeg, image/png o image/webp) y un nombre
class ImageUpload(
    val bytes: ByteArray,
    val mimeType: String,
    val fileName: String
)

// Intermediario entre los ViewModel y la API.
// Pasa los datos de la API al modelo Artwork de la app y convierte los fallos en mensajes claros.
@Singleton
class ArtworkRepository @Inject constructor(
    private val api: ArtworkApiService,
    private val auth: AuthRepository,
    private val categoryDao: CategoryDao
) {

    // Contador que sube cada vez que se crea, edita o borra una obra. Las pantallas con listas
    // (Inicio, Explorar y Perfil) lo observan y vuelven a pedir los datos a la API.
    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes.asStateFlow()

    private fun notifyChange() {
        _changes.value = _changes.value + 1
    }

    // Id del usuario con la sesión iniciada (null si no hay sesión)
    suspend fun currentUserId(): Int? = auth.user.value.getOrNull()?.id

    // Lista de obras. search y category son opcionales (null = sin filtro)
    suspend fun getArtworks(search: String? = null, category: String? = null): Result<List<Artwork>> {
        return try {
            val response = api.getArtworks(search = search, category = category)
            Result.success(response.data.map { it.toArtwork() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Una obra por su id
    suspend fun getArtwork(id: String): Result<Artwork> {
        // Si el id no es un número la obra no puede existir
        val numericId = id.toIntOrNull() ?: return Result.failure(LocalizedException(R.string.error_art_not_found))
        return try {
            Result.success(api.getArtwork(numericId).toArtwork())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Nombres de las categorías para el filtro y para el formulario
    suspend fun getCategories(): Result<List<String>> {
        return try {
            val categories = api.getCategories()
            // La API sigue siendo la fuente de verdad. Una avería de la caché no impide usarla.
            try {
                categoryDao.replaceAll(categories.mapIndexed { index, category ->
                    CachedCategory(category.id, category.name, index)
                })
            } catch (_: SQLiteException) {
                // Se pueden seguir mostrando las categorías de la API.
            }
            Result.success(categories.map { it.name })
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            // Solo se usa Room cuando hay un fallo de conexión, no para ocultar errores HTTP.
            val cached = try {
                categoryDao.getAll()
            } catch (_: SQLiteException) {
                emptyList()
            }
            if (cached.isNotEmpty()) Result.success(cached.map { it.name })
            else Result.failure(localizedError(e))
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Publica una obra nueva: la imagen se sube como archivo (multipart), no como texto
    suspend fun createArtwork(
        title: String,
        description: String,
        categories: List<String>,
        image: ImageUpload
    ): Result<Artwork> {
        return try {
            val parts = buildParts(title, description, categories, image)
            val created = api.createArtwork(parts).toArtwork()
            notifyChange()
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Edita una obra. Si image es null se conserva la imagen que ya tiene
    suspend fun updateArtwork(
        id: String,
        title: String,
        description: String,
        categories: List<String>,
        image: ImageUpload?
    ): Result<Artwork> {
        val numericId = id.toIntOrNull() ?: return Result.failure(LocalizedException(R.string.error_art_not_found))
        return try {
            val parts = buildParts(title, description, categories, image)
            val updated = api.updateArtwork(numericId, parts).toArtwork()
            notifyChange()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Borra una obra (la API también borra su imagen de Cloudinary)
    suspend fun deleteArtwork(id: String): Result<Unit> {
        val numericId = id.toIntOrNull() ?: return Result.failure(LocalizedException(R.string.error_art_not_found))
        return try {
            val response = api.deleteArtwork(numericId)
            // Un 401, 403 o 404 no lanza excepción por sí solo: se convierte en HttpException
            if (!response.isSuccessful) throw HttpException(response)
            notifyChange()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(localizedError(e))
        }
    }

    // Perfil del usuario con la sesión iniciada y sus obras (GET /api/users/me)
    suspend fun getMyProfile(): Result<MyProfile> {
        val session = auth.user.value.getOrNull()
            ?: return Result.failure(ProfileLoadException(ProfileError.SESSION_REQUIRED))

        return try {
            val response = api.getMyProfile()
            // La sesión puede cambiar mientras Retrofit espera la respuesta.
            if (auth.user.value.getOrNull() != session) {
                Result.failure(ProfileLoadException(ProfileError.SESSION_REQUIRED))
            } else {
                Result.success(response.toMyProfile(expectedUserId = session.id))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val reason = when {
                e is HttpException && e.code() == 401 -> ProfileError.SESSION_REQUIRED
                e is HttpException && e.code() == 404 -> ProfileError.NOT_FOUND
                e is IOException -> ProfileError.NETWORK
                else -> ProfileError.UNEXPECTED
            }
            Result.failure(ProfileLoadException(reason))
        }
    }

    // Monta las partes del multipart/form-data: los campos de texto, "categories" repetido una vez
    // por categoría y el archivo en el campo "image". Solo se añade lo que viene informado.
    private fun buildParts(
        title: String,
        description: String,
        categories: List<String>,
        image: ImageUpload?
    ): List<MultipartBody.Part> {
        val parts = mutableListOf<MultipartBody.Part>()
        parts.add(MultipartBody.Part.createFormData("title", title))
        parts.add(MultipartBody.Part.createFormData("description", description))
        categories.forEach { name ->
            parts.add(MultipartBody.Part.createFormData("categories", name))
        }
        if (image != null) {
            val body = image.bytes.toRequestBody(image.mimeType.toMediaType())
            parts.add(MultipartBody.Part.createFormData("image", image.fileName, body))
        }
        return parts
    }

    // Elige el mensaje según el tipo de fallo
    private fun localizedError(e: Exception): LocalizedException {
        return when {
            e is HttpException -> httpErrorMessage(e)
            e is IOException -> LocalizedException(R.string.error_network)
            else -> LocalizedException(R.string.error_unexpected)
        }
    }

    private fun httpErrorMessage(e: HttpException): LocalizedException {
        val apiMessage = readApiMessage(e)
        return when (e.code()) {
            401 -> LocalizedException(R.string.error_session)
            403 -> LocalizedException(R.string.error_owner)
            404 -> LocalizedException(R.string.error_art_not_found)
            else -> LocalizedException(R.string.error_server, e.code(), detail = apiMessage)
        }
    }

    // Lee el mensaje que manda el backend: { status, message, errors: [{ field, message }] }.
    // Si hay mensajes por campo se enseñan esos (son más concretos); si no, el message.
    private fun readApiMessage(e: HttpException): String? {
        return try {
            val body = e.response()?.errorBody()?.string()
            if (body.isNullOrBlank()) return null
            val json = JSONObject(body)
            val fieldMessages = mutableListOf<String>()
            val errors = json.optJSONArray("errors")
            if (errors != null) {
                for (i in 0 until errors.length()) {
                    val text = errors.optJSONObject(i)?.optString("message").orEmpty()
                    if (text.isNotBlank() && text !in fieldMessages) fieldMessages.add(text)
                }
            }
            if (fieldMessages.isNotEmpty()) {
                fieldMessages.joinToString("\n")
            } else {
                json.optString("message").ifBlank { null }
            }
        } catch (_: Exception) {
            null
        }
    }
}

// Convierte la obra de la API en el modelo que usan las pantallas
fun ArtworkDto.toArtwork(): Artwork {
    val allCategories = categories ?: emptyList()
    return Artwork(
        id = id.toString(),
        title = title,
        description = description ?: "",
        authorName = author.orEmpty(),
        imageUrl = imageUrl,
        // Las tarjetas enseñan una sola categoría: la primera
        category = allCategories.firstOrNull().orEmpty(),
        authorId = authorId,
        categories = allCategories
    )
}

// Convierte el perfil de la API en los modelos del perfil
fun MeDto.toMyProfile(expectedUserId: Int): MyProfile {
    // No se acepta un perfil de otro usuario, aunque la API lo devuelva por error.
    require(id == expectedUserId)

    return MyProfile(
        profile = ArtistProfile(
            fullName = fullName?.ifBlank { null } ?: username,
            username = username,
            location = location?.ifBlank { null },
            bio = portfolio?.description?.ifBlank { null },
            portfolioTitle = portfolio?.title?.ifBlank { null },
            avatarUrl = avatarUrl?.ifBlank { null }
        ),
        artworks = artworks.orEmpty()
            .filter { it.authorId == expectedUserId }
            .distinctBy { it.id }
            .map { it.toArtwork() }
    )
}
