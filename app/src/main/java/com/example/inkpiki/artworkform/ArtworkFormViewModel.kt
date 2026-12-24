package com.example.inkpiki.artworkform

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.UiText
import com.example.inkpiki.core.localization.toUiText
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.inkpiki.artDetails.data.ArtworkRepository
import com.example.inkpiki.artDetails.data.ImageUpload
import com.example.inkpiki.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado del formulario de crear y editar obras
data class ArtworkFormUiState(
    val isEditing: Boolean = false,
    // true mientras se cargan los datos de la obra que se va a editar
    val isLoadingArtwork: Boolean = false,
    // Error al cargar la obra que se quiere editar (no existe, no es tuya...)
    val loadError: UiText? = null,
    val title: String = "",
    val description: String = "",
    val availableCategories: List<String> = emptyList(),
    val selectedCategories: List<String> = emptyList(),
    // Imagen nueva elegida (galería o cámara), para la vista previa
    val newImageUri: Uri? = null,
    // Imagen que ya tiene la obra (solo al editar)
    val currentImageUrl: String? = null,
    val isPreparingImage: Boolean = false,
    val isSubmitting: Boolean = false,
    // Mensaje de validación o error de la API, visible encima del botón
    val errorMessage: UiText? = null,
    // true cuando la API ha guardado la obra: la pantalla se cierra
    val isSaved: Boolean = false
)

@HiltViewModel
class ArtworkFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ArtworkRepository,
    private val imageReader: ImageFileReader
) : ViewModel() {

    // La ruta de editar (Routes.ArtworkEdit) lleva el id de la obra; la de crear (Routes.ArtworkCreate)
    // no tiene parámetros y toRoute falla: en ese caso el id es null y el formulario es de publicar
    private val artworkId: String? =
        runCatching { savedStateHandle.toRoute<Routes.ArtworkEdit>().artworkId }.getOrNull()

    private val _uiState = MutableStateFlow(
        ArtworkFormUiState(isEditing = artworkId != null, isLoadingArtwork = artworkId != null)
    )
    val uiState: StateFlow<ArtworkFormUiState> = _uiState.asStateFlow()

    // Imagen elegida, ya lista para subir
    private var preparedImage: ImageUpload? = null

    init {
        loadCategories()
        if (artworkId != null) {
            loadArtwork(artworkId)
        }
    }

    // Las categorías salen de GET /api/categories (el backend rechaza las que no existen)
    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().onSuccess { names ->
                _uiState.value = _uiState.value.copy(availableCategories = names)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    errorMessage = error.toUiText(R.string.error_categories)
                )
            }
        }
    }

    // Al editar: se cargan los datos de la obra y se comprueba que es del usuario
    private fun loadArtwork(id: String) {
        viewModelScope.launch {
            val result = repository.getArtwork(id)
            val artwork = result.getOrNull()
            if (artwork == null) {
                _uiState.value = _uiState.value.copy(
                    isLoadingArtwork = false,
                    loadError = result.exceptionOrNull().toUiText(R.string.error_art_load)
                )
                return@launch
            }

            // Solo el autor puede editar (el backend también lo comprueba y respondería 403)
            val currentUserId = repository.currentUserId()
            if (currentUserId == null || artwork.authorId != currentUserId) {
                _uiState.value = _uiState.value.copy(
                    isLoadingArtwork = false,
                    loadError = UiText(R.string.error_edit_owner)
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoadingArtwork = false,
                title = artwork.title,
                description = artwork.description,
                selectedCategories = artwork.categories,
                currentImageUrl = artwork.imageUrl
            )
        }
    }

    fun onTitleChange(value: String) {
        _uiState.value = _uiState.value.copy(title = value, errorMessage = null)
    }

    fun onDescriptionChange(value: String) {
        _uiState.value = _uiState.value.copy(description = value, errorMessage = null)
    }

    // Marca o desmarca una categoría. Una obra puede tener entre 1 y 5
    fun onToggleCategory(name: String) {
        val selected = _uiState.value.selectedCategories
        val updated = when {
            name in selected -> selected - name
            selected.size < MAX_CATEGORIES -> selected + name
            else -> {
                _uiState.value = _uiState.value.copy(
                    errorMessage = UiText(R.string.error_max_categories, MAX_CATEGORIES)
                )
                return
            }
        }
        _uiState.value = _uiState.value.copy(selectedCategories = updated, errorMessage = null)
    }

    // Se llama cuando el usuario elige una foto de la galería o hace una con la cámara
    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isPreparingImage = true, errorMessage = null)
            imageReader.prepare(uri)
                .onSuccess { image ->
                    preparedImage = image
                    _uiState.value = _uiState.value.copy(isPreparingImage = false, newImageUri = uri)
                }
                .onFailure { error ->
                    // Se conserva la imagen que hubiera antes
                    _uiState.value = _uiState.value.copy(
                        isPreparingImage = false,
                        errorMessage = error.toUiText(R.string.error_unexpected)
                    )
                }
        }
    }

    // Valida el formulario y, si está bien, llama a POST (crear) o PUT (editar)
    fun submit() {
        val state = _uiState.value
        if (state.isSubmitting || state.isPreparingImage) return

        val title = state.title.trim()
        val description = state.description.trim()
        val image = preparedImage

        val validationError = when {
            title.isEmpty() -> UiText(R.string.error_title_required)
            title.length > MAX_TITLE -> UiText(R.string.error_title_length, MAX_TITLE)
            description.length > MAX_DESCRIPTION ->
                UiText(R.string.error_description_length, MAX_DESCRIPTION)
            state.selectedCategories.isEmpty() -> UiText(R.string.error_category_required)
            // Al crear la imagen es obligatoria; al editar es opcional (si no, se conserva la actual)
            !state.isEditing && image == null -> UiText(R.string.form_choose_image)
            else -> null
        }
        if (validationError != null) {
            _uiState.value = state.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)

            val result = if (artworkId == null && image != null) {
                repository.createArtwork(title, description, state.selectedCategories, image)
            } else if (artworkId != null) {
                repository.updateArtwork(artworkId, title, description, state.selectedCategories, image)
            } else {
                return@launch
            }

            result
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isSubmitting = false, isSaved = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = error.toUiText(R.string.error_save)
                    )
                }
        }
    }

    private companion object {
        const val MAX_CATEGORIES = 5
        const val MAX_TITLE = 120
        const val MAX_DESCRIPTION = 2000
    }
}
