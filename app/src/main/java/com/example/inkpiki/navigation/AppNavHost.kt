package com.example.inkpiki.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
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
    // no apila pantallas repetidas y el gesto atrás vuelve siempre a Home.
    // route es uno de los objetos de Routes (Routes.Home, Routes.Discover o Routes.Profile)
    val navigateToTab: (Routes) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo<Routes.Home> { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    // startDestination = la primera pantalla que se ve (el login)
    NavHost(navController = navController, startDestination = Routes.Login) {

        // Pantalla de login
        composable<Routes.Login> {
            LoginScreen(
                // Si el login es correcto vamos a Home y borramos el login del historial
                onLoginSuccess = {
                    navController.navigate(Routes.Home) {
                        popUpTo<Routes.Login> { inclusive = true }
                    }
                },
                // Si pulsa "Regístrate" vamos al registro
                onGoToRegister = { navController.navigate(Routes.Register) }
            )
        }

        // Pantalla de registro
        composable<Routes.Register> {
            RegisterScreen(
                // Al crear la cuenta volvemos al login
                onRegisterSuccess = { navController.popBackStack() },
                // Botón de volver
                onBackToLogin = { navController.popBackStack() }
            )
        }

        // Home: pantalla real, con la barra de búsqueda y la lista de obras
        composable<Routes.Home> {
            HomeScreen(
                onNavigateToHome = { navigateToTab(Routes.Home) },
                onNavigateToExplore = { navigateToTab(Routes.Discover) },
                onNavigateToProfile = { navigateToTab(Routes.Profile) },
                // Al pulsar una obra vamos a su detalle pasando el id
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.ArtworkDetail(artworkId))
                },
                // "Crear mi portfolio" abre el formulario para publicar una obra
                onCreateArtwork = { navController.navigate(Routes.ArtworkCreate) }
            )
        }

        // Explorar: todas las obras de la API, con búsqueda y filtro por categoría
        composable<Routes.Discover> {
            DiscoverScreen(
                onNavigateToHome = { navigateToTab(Routes.Home) },
                onNavigateToProfile = { navigateToTab(Routes.Profile) },
                // Al pulsar una obra vamos a su detalle (y atrás vuelve a Explorar)
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.ArtworkDetail(artworkId))
                }
            )
        }

        // Perfil del usuario: sus datos y sus obras vienen de la API
        composable<Routes.Profile> {
            ProfileScreen(
                onNavigateToHome = { navigateToTab(Routes.Home) },
                onNavigateToExplore = { navigateToTab(Routes.Discover) },
                // Al pulsar una obra vamos a su detalle (y atrás vuelve al perfil)
                onArtworkClick = { artworkId ->
                    navController.navigate(Routes.ArtworkDetail(artworkId))
                },
                // El botón + abre el formulario para publicar una obra
                onCreateArtwork = { navController.navigate(Routes.ArtworkCreate) },
                // Al cerrar sesión se borra tdo el historial y se vuelve al login
                onLogout = {
                    navController.navigate(Routes.Login) {
                        popUpTo<Routes.Home> { inclusive = true }
                    }
                }
            )
        }

        // Publicar una obra nueva. Al guardarla se vuelve a la pantalla anterior, que se refresca sola
        composable<Routes.ArtworkCreate> {
            ArtworkFormScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Editar una obra: la ruta lleva el id (el ViewModel lo lee de Routes.ArtworkEdit)
        composable<Routes.ArtworkEdit> {
            ArtworkFormScreen(onNavigateBack = { navController.popBackStack() })
        }

        // Detalle de obra: la ruta lleva el id como parámetro
        composable<Routes.ArtworkDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Routes.ArtworkDetail>()
            ArtworkDetailScreen(
                artworkId = route.artworkId,
                // Botón de arriba y gesto atrás: vuelve a la pantalla anterior
                onNavigateBack = { navController.popBackStack() },
                // Solo el autor ve el botón de editar: abre el formulario con los datos de la obra
                onEdit = { id -> navController.navigate(Routes.ArtworkEdit(id)) }
            )
        }
    }
}
