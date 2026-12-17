package com.example.inkpiki.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inkpiki.artDetails.ArtworkDetailScreen
import com.example.inkpiki.artworkform.ArtworkFormScreen
import com.example.inkpiki.discover.DiscoverScreen
import com.example.inkpiki.features.auth.presentation.login.LoginScreen
import com.example.inkpiki.features.auth.presentation.register.RegisterScreen
import com.example.inkpiki.home.HomeScreen // NUEVO: ya no usamos el catálogo provisional
import com.example.inkpiki.profile.ProfileScreen // NUEVO

@Composable
fun AppNavHost() {
    // El navController pa mover de pantalla a pantalla
    val navController = rememberNavController()

    // Cambio de pestaña de la barra inferior (Inicio / Explorar / Perfil):
    // no apila pantallas repetidas y el gesto atrás vuelve siempre a Home
    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // startDestination = la primera pantalla que se ve (el login)
    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        // Pantalla de login
        composable(Routes.LOGIN) {
            LoginScreen(
                // Si el login es correcto vamos a Home y borramos el login del historial
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                // Si pulsa "Regístrate" vamos al registro
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        // Pantalla de registro
        composable(Routes.REGISTER) {
            RegisterScreen(
                // Al crear la cuenta volvemos al login
                onRegisterSuccess = { navController.popBackStack() },
                // Botón de volver
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // Home: pantalla real, con la barra de búsqueda y la lista de obras
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToHome = { navigateToTab(Routes.HOME) },
                onNavigateToExplore = { navigateToTab(Routes.DISCOVER) },
                onNavigateToProfile = { navigateToTab(Routes.PROFILE) },
                // Al pulsar una obra vamos a su detalle pasando el id
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.artworkDetail(artworkId))
                },
                // "Crear mi portfolio" abre el formulario para publicar una obra
                onCreateArtwork = { navController.navigate(Routes.ARTWORK_CREATE) }
            )
        }

        // Explorar: todas las obras de la API, con búsqueda y filtro por categoría
        composable(Routes.DISCOVER) {
            DiscoverScreen(
                onNavigateToHome = { navigateToTab(Routes.HOME) },
                onNavigateToProfile = { navigateToTab(Routes.PROFILE) },
                // Al pulsar una obra vamos a su detalle (y atrás vuelve a Explorar)
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.artworkDetail(artworkId))
                }
            )
        }

        // Perfil del usuario: sus datos y sus obras vienen de la API
        composable(Routes.PROFILE) {
            ProfileScreen(
                onNavigateToHome = { navigateToTab(Routes.HOME) },
                onNavigateToExplore = { navigateToTab(Routes.DISCOVER) },
                // Al pulsar una obra vamos a su detalle (y atrás vuelve al perfil)
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.artworkDetail(artworkId))
                },
                // El botón + abre el formulario para publicar una obra
                onCreateArtwork = { navController.navigate(Routes.ARTWORK_CREATE) },
                // Al cerrar sesión se borra todo el historial y se vuelve al login
                onLogout = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        // Publicar una obra nueva. Al guardarla se vuelve a la pantalla anterior, que se refresca sola
        composable(Routes.ARTWORK_CREATE) {
            ArtworkFormScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Editar una obra: la ruta lleva el id (el ViewModel lo lee de los argumentos)
        composable(
            route = Routes.ARTWORK_EDIT,
            arguments = listOf(
                navArgument(Routes.ARTWORK_ID_ARG) { type = NavType.StringType }
            )
        ) {
            ArtworkFormScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Detalle de obra: la ruta lleva el id como parámetro
        composable(
            route = Routes.ARTWORK_DETAIL,
            arguments = listOf(
                navArgument(Routes.ARTWORK_ID_ARG) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val artworkId = backStackEntry.arguments?.getString(Routes.ARTWORK_ID_ARG).orEmpty()
            ArtworkDetailScreen(
                artworkId = artworkId,
                // Botón de arriba y gesto atrás: vuelve a la pantalla anterior
                onNavigateBack = { navController.popBackStack() },
                // Solo el autor ve el botón de editar: abre el formulario con los datos de la obra
                onEdit = { id -> navController.navigate(Routes.artworkEdit(id)) }
            )
        }
    }
}