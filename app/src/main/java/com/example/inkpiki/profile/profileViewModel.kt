package com.example.inkpiki.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.artDetails.Artwork
import com.example.inkpiki.artDetails.data.ArtworkRepository
import com.example.inkpiki.features.auth.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

// Estado de la pantalla de perfil
data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: ArtistProfile? = null,
    // Obras del usuario con la sesión iniciada (GET /api/users/me)
    val artworks: List<Artwork> = emptyList(),
    val errorMessage: String? = null,
    // Pestaña seleccionada: 0 = Obras, 1 = Colecciones, 2 = Bocetos y proceso
    val selectedTab: Int = 0
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ArtworkRepository,
    private val auth: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        // El perfil se vuelve a pedir cada vez que se crea, edita o borra una obra
        // (repository.changes) y cuando cambia el usuario de la sesión (otro usuario inicia sesión).
        viewModelScope.launch {
            combine(repository.changes, auth.user) { _, session -> session.getOrNull()?.id }
                .collectLatest { userId ->
                    if (userId == null) {
                        // Sin sesión: se vacía para no enseñar datos del usuario anterior
                        _uiState.value = ProfileUiState(isLoading = false)
                    } else {
                        fetchProfile()
                    }
                }
        }
    }

    // Pide el perfil a la API. Se usa también en el botón de reintentar
    fun loadProfile() {
        viewModelScope.launch { fetchProfile() }
    }

    private suspend fun fetchProfile() {
        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        val result = repository.getMyProfile()
        val me = result.getOrNull()
        if (me == null) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                errorMessage = result.exceptionOrNull()?.message ?: "No se pudo cargar el perfil"
            )
        } else {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                profile = me.profile,
                artworks = me.artworks
            )
        }
    }

    fun onTabSelected(index: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = index)
    }

    // Cierra la sesión: la pantalla se encarga de volver al login
    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            auth.logout()
            onLogout()
        }
    }
}
