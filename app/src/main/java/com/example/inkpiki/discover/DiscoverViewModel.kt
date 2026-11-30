package com.example.inkpiki.discover

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.inkpiki.artDetails.Artwork
import com.example.inkpiki.artDetails.ArtworkMocks

class DiscoverViewModel : ViewModel() {
    // Texto de la barra de búsqueda (por ahora solo se guarda; todavía no filtra)
    var query by mutableStateOf("")
        private set

    // Obras a mostrar (mock; en el futuro vendrán de la API con búsqueda y filtros)
    val artworks: List<Artwork> = ArtworkMocks.all

    fun onQueryChange(newQuery: String) {
        query = newQuery
    }
}