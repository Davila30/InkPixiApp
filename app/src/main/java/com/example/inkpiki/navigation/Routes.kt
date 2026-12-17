package com.example.inkpiki.navigation

// Aquí guardo los nombres de las pantallas.
// Uso const val en vez de @Serializable para que sea más fácil.
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DISCOVER = "discover" // NUEVO: la pestaña Explorar de la barra inferior
    const val PROFILE = "profile" // NUEVO: la pestaña Perfil de la barra inferior

    // Detalle de obra: la ruta lleva el id de la obra como parámetro
    const val ARTWORK_ID_ARG = "artworkId"
    const val ARTWORK_DETAIL = "artwork/{$ARTWORK_ID_ARG}"

    // Construye la ruta real: artworkDetail("3") -> "artwork/3"
    fun artworkDetail(artworkId: String) = "artwork/$artworkId"

    // Publicar una obra nueva (sin parámetros)
    const val ARTWORK_CREATE = "artwork_create"

    // Editar una obra existente: la ruta lleva el id de la obra
    const val ARTWORK_EDIT = "artwork_edit/{$ARTWORK_ID_ARG}"

    // Construye la ruta real: artworkEdit("3") -> "artwork_edit/3"
    fun artworkEdit(artworkId: String) = "artwork_edit/$artworkId"
}