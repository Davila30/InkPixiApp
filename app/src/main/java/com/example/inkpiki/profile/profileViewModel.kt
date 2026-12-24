package com.example.inkpiki.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.artDetails.data.ArtworkRepository
import com.example.inkpiki.features.auth.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isLoading: Boolean = true,
    val content: MyProfile? = null,
    val error: ProfileError? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ArtworkRepository,
    private val auth: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val refreshRequests = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            // Una sola vía de carga: al cambiar la sesión, las obras o al reintentar.
            // collectLatest cancela la petición anterior y evita respuestas fuera de orden.
            combine(auth.user, repository.changes, refreshRequests) { session, _, _ ->
                session.getOrNull()
            }.collectLatest { session ->
                if (session == null) {
                    _uiState.value = ProfileUiState(
                        isLoading = false,
                        error = ProfileError.SESSION_REQUIRED
                    )
                    return@collectLatest
                }

                // Nunca conservamos los datos de la cuenta anterior durante una carga.
                _uiState.value = ProfileUiState()
                val result = repository.getMyProfile()

                // Comprobación adicional por si cambia la sesión durante la petición.
                if (auth.user.value.getOrNull() != session) return@collectLatest

                _uiState.value = result.fold(
                    onSuccess = { ProfileUiState(isLoading = false, content = it) },
                    onFailure = {
                        ProfileUiState(
                            isLoading = false,
                            error = (it as? ProfileLoadException)?.reason ?: ProfileError.UNEXPECTED
                        )
                    }
                )
            }
        }
    }

    fun loadProfile() {
        refreshRequests.update { it + 1 }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = false, error = ProfileError.SESSION_REQUIRED)
            auth.logout()
            onLogout()
        }
    }
}
