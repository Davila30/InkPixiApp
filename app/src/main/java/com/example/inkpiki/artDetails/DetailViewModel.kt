package com.example.inkpiki.artDetails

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
    val errorMessage: String? = null
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: ArtworkRepository
) : ViewModel() {

    // _uiState solo se cambia aquí dentro; la pantalla lee uiState, que no se puede modificar
    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    // Pide a la API la obra con ese id
    fun loadArtwork(id: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState(isLoading = true)

            repository.getArtwork(id)
                .onSuccess { artwork ->
                    _uiState.value = DetailUiState(isLoading = false, artwork = artwork)
                }
                .onFailure { error ->
                    _uiState.value = DetailUiState(isLoading = false, errorMessage = error.message)
                }
        }
    }
}
