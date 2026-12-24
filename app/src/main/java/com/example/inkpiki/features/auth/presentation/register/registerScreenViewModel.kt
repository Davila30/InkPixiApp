package com.example.inkpiki.features.auth.presentation.register

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.UiText
import com.example.inkpiki.core.localization.toUiText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.features.auth.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val userNameState = TextFieldState()
    val emailState = TextFieldState()
    val passwordState = TextFieldState()
    // Lo que se escribe en el campo "Confirma tu contraseña"
    val confirmPasswordState = TextFieldState()
    var acceptTerms by mutableStateOf(false)

    var errorMessage by mutableStateOf<UiText?>(null)
    var isLoading by mutableStateOf(false)

    fun onRegisterClick(onSuccess: () -> Unit) {
        if (isLoading) return
        val username = userNameState.text.toString()
        val email = emailState.text.toString()
        val password = passwordState.text.toString()
        val confirmPassword = confirmPasswordState.text.toString()
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = UiText(R.string.error_required_fields)
            return
        }
        if (!email.contains("@")) {
            errorMessage = UiText(R.string.error_invalid_email)
            return
        }
        if (password.length < 6) {
            errorMessage = UiText(R.string.error_password_length)
            return
        }
        // Las dos contraseñas tienen que ser iguales
        if (password != confirmPassword) {
            errorMessage = UiText(R.string.error_password_match)
            return
        }
        if (!acceptTerms) {
            errorMessage = UiText(R.string.error_terms)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.register(username, email, password)
            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { error ->
                errorMessage = error.toUiText(R.string.error_register)
            }
        }
    }
}
