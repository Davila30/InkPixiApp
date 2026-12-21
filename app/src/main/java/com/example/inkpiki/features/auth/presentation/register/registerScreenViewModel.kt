package com.example.inkpiki.features.auth.presentation.register

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inkpiki.features.auth.data.AuthRemoteDatasource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authDatasource: AuthRemoteDatasource
) : ViewModel() {

    // StateBased field
    val userNameState = TextFieldState()
    //var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    // Lo que se escribe en el campo "Confirma tu contraseña"
    var confirmPassword by mutableStateOf("")
    var acceptTerms by mutableStateOf(false)

    var errorMessage by mutableStateOf("")
    var isLoading by mutableStateOf(false)

    fun onRegisterClick(onSuccess: () -> Unit) {
        if (userNameState.text.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Rellena todos los campos"
            return
        }
        if (!email.contains("@")) {
            errorMessage = "El correo no es válido"
            return
        }
        if (password.length < 6) {
            errorMessage = "La contraseña debe tener al menos 6 caracteres"
            return
        }
        // Las dos contraseñas tienen que ser iguales
        if (password != confirmPassword) {
            errorMessage = "Las contraseñas no coinciden"
            return
        }
        if (!acceptTerms) {
            errorMessage = "Debes aceptar los términos"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = ""
            val result = authDatasource.register(userNameState.text.toString(), email, password)
            isLoading = false

            result.onSuccess {
                onSuccess()
            }.onFailure { error ->
                errorMessage = error.message ?: "Error al registrar"
            }
        }
    }
}