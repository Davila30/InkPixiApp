package com.example.inkpiki.artDetails

data class Artwork(
    val id: String,
    val title: String,
    val description: String,
    val authorName: String,
    val imageUrl: String?,
    // Primera categoría de la obra: es la que enseñan las tarjetas
    val category: String,
    // Id del autor: se compara con el usuario de la sesión para saber si la obra es suya
    val authorId: Int = 0,
    // Todas las categorías de la obra (la API admite varias)
    val categories: List<String> = emptyList()
)
