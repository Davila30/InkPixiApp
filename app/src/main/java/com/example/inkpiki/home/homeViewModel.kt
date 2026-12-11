package com.example.inkpiki.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.artDetails.Artwork
import com.example.inkpiki.artDetails.data.ArtworkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado de la pantalla Home: cargando, lista de obras o mensaje de error
data class HomeUiState(
    val isLoading: Boolean = false,
    val artworks: List<Artwork> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class homeViewModel @Inject constructor(
    private val repository: ArtworkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Texto actual de la barra de búsqueda
    var query by mutableStateOf("")
        private set

    init {
        loadArtworks()
    }

    // Pide las obras a la API
    fun loadArtworks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getArtworks()
                .onSuccess { artworks ->
                    _uiState.value = HomeUiState(artworks = artworks)
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState(errorMessage = error.message)
                }
        }
    }

    // Obras que coinciden con lo escrito en la barra (de las que ya se han cargado)
    fun filteredArtworks(artworks: List<Artwork>): List<Artwork> {
        val text = query.trim()
        if (text.isEmpty()) return artworks
        return artworks.filter { artwork ->
            artwork.title.contains(text, ignoreCase = true) ||
                    artwork.authorName.contains(text, ignoreCase = true) ||
                    artwork.category.contains(text, ignoreCase = true)
        }
    }

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }

    fun onSearch() {
        // Aquí irá la búsqueda en la API
    }
}
