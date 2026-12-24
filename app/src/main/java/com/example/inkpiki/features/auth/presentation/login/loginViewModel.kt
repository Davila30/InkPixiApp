package com.example.inkpiki.features.auth.presentation.login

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
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val emailState = TextFieldState()
    val passwordState = TextFieldState()
    var errorMessage by mutableStateOf<UiText?>(null)
    var isLoading by mutableStateOf(false)

    fun onLoginClick(onSuccess: () -> Unit) {
        if (isLoading) return
        val email = emailState.text.toString()
        val password = passwordState.text.toString()
        if (email.isBlank() || password.isBlank()) {
            errorMessage = UiText(R.string.error_required_fields)
            return
        }
        if (!email.contains("@")) {
            errorMessage = UiText(R.string.error_invalid_email)
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val result = authRepository.login(email, password)
            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { error ->
                errorMessage = error.toUiText(R.string.error_login)
            }
        }
    }
}
