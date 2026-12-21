package com.example.inkpiki.navigation

import kotlinx.serialization.Serializable

// Rutas de la app con navegación segura por tipos (Navigation Compose + kotlinx.serialization).
//
// En vez de textos sueltos como "artwork/3", cada pantalla es un tipo @Serializable:
//  - las pantallas sin parámetros son objetos (data object);
//  - las pantallas con parámetros son clases de datos, y sus propiedades son los argumentos.
//
// Se usan así:
//   navController.navigate(Routes.Home)                    // pantalla sin parámetros
//   navController.navigate(Routes.ArtworkDetail("3"))      // pantalla con parámetro
//   composable<Routes.ArtworkDetail> { entry -> entry.toRoute<Routes.ArtworkDetail>().artworkId }
//
// Así el compilador comprueba que no se olvida ningún parámetro ni se escribe mal una ruta.
sealed class Routes {

    // Pantalla de inicio de sesión (es la primera que se ve)
    @Serializable
    data object Login:Routes() // Esto es lo correcto

    // Pantalla de registro
    @Serializable
    data object Register

    // Inicio: buscador y lista de obras
    @Serializable
    data object Home

    // Explorar: todas las obras con búsqueda y filtro por categoría
    @Serializable
    data object Discover

    // Perfil del usuario con la sesión iniciada
    @Serializable
    data object Profile

    // Publicar una obra nueva (sin parámetros)
    @Serializable
    data object ArtworkCreate

    // Editar una obra existente: lleva el id de la obra
    @Serializable
    data class ArtworkEdit(val artworkId: String)

    // Detalle de una obra: lleva el id de la obra
    @Serializable
    data class ArtworkDetail(val artworkId: String)
}
