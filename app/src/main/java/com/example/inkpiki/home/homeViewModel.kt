package com.example.inkpiki.home

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.UiText
import com.example.inkpiki.core.localization.toUiText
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

// Estado de la pantalla Home
data class HomeUiState(
    val isLoading: Boolean = false,
    val artworks: List<Artwork> = emptyList(),
    val errorMessage: UiText? = null,
    val categories: List<String> = emptyList(), // Vienen de GET /api/categories
    val selectedCategory: String? = null // null = todas las categorías
)

@HiltViewModel
class homeViewModel @Inject constructor(
    private val repository: ArtworkRepository
) : ViewModel() {

    // _uiState solo se cambia aquí dentro; la pantalla lee uiState, que no se puede modificar
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Texto actual de la barra de búsqueda
    var query by mutableStateOf("")
        private set

    // Al crear el ViewModel se piden las categorías y las obras. Las obras se vuelven a pedir
    // cada vez que se crea, edita o borra una (así el feed refleja el cambio al volver a Inicio)
    init {
        loadCategories()
        viewModelScope.launch {
            repository.changes.collect { loadArtworks() }
        }
    }

    // Pide las obras a la API con la búsqueda y la categoría elegidas
    fun loadArtworks() {
        val search = query.trim().ifEmpty { null }
        val category = _uiState.value.selectedCategory

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            repository.getArtworks(search = search, category = category)
                .onSuccess { artworks ->
                    _uiState.value = _uiState.value.copy(isLoading = false, artworks = artworks)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(isLoading = false, artworks = emptyList(), errorMessage = error.toUiText(R.string.error_unexpected))
                }
        }
    }

    // Pide las categorías para los botones del filtro. Si falla, el filtro no se muestra
    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().onSuccess { names ->
                _uiState.value = _uiState.value.copy(categories = names)
            }
        }
    }

    // Se llama cada vez que el usuario escribe en el buscador
    fun onQueryChange(newQuery: String) {
        query = newQuery
        // Si se borra el texto (por ejemplo con la X) se vuelve a cargar todo
        if (newQuery.isEmpty()) {
            loadArtworks()
        }
    }

    // Al pulsar buscar en el teclado
    fun onSearch() {
        loadArtworks()
    }

    // Al pulsar una categoría: si ya estaba elegida se quita el filtro
    fun onCategoryClick(category: String) {
        val current = _uiState.value.selectedCategory
        val newCategory = if (current == category) null else category
        _uiState.value = _uiState.value.copy(selectedCategory = newCategory)
        loadArtworks()
    }
}
