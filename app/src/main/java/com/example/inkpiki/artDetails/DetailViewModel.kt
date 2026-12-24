package com.example.inkpiki.artDetails

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.UiText
import com.example.inkpiki.core.localization.toUiText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.artDetails.data.ArtworkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado de la pantalla de detalle
data class DetailUiState(
    val isLoading: Boolean = true,
    val artwork: Artwork? = null,
    val errorMessage: UiText? = null,
    // true si la obra es del usuario con la sesión iniciada: solo él ve editar y borrar
    val isOwner: Boolean = false,
    val isDeleting: Boolean = false,
    val deleteError: UiText? = null,
    // true cuando la API ha borrado la obra: la pantalla vuelve atrás
    val deleted: Boolean = false
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: ArtworkRepository
) : ViewModel() {

    // _uiState solo se cambia aquí dentro; la pantalla lee uiState, que no se puede modificar
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Pide a la API la obra con ese id y mira si es del usuario de la sesión
    fun loadArtwork(id: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)

            val result = repository.getArtwork(id)
            val artwork = result.getOrNull()
            if (artwork == null) {
                _uiState.value = DetailUiState(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull().toUiText(R.string.error_art_not_found)
                )
                return@launch
            }

            // id del usuario de la sesión === authorId de la obra
            val currentUserId = repository.currentUserId()
            _uiState.value = DetailUiState(
                isLoading = false,
                artwork = artwork,
                isOwner = currentUserId != null && currentUserId == artwork.authorId
            )
        }
    }

    // Solo se llama cuando el usuario confirma en el AlertDialog
    fun deleteArtwork() {
        val state = _uiState.value
        val artwork = state.artwork ?: return
        // Aunque la pantalla no enseña el botón a otros usuarios, aquí se vuelve a comprobar
        if (!state.isOwner || state.isDeleting) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDeleting = true, deleteError = null)

            repository.deleteArtwork(artwork.id)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isDeleting = false, deleted = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        deleteError = error.toUiText(R.string.error_delete)
                    )
                }
        }
    }
}
