package com.example.inkpiki.features.auth.presentation.register

import androidx.compose.ui.res.stringResource
import com.example.inkpiki.R
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.inkpiki.features.auth.presentation.components.AuthScreenLayout
import com.example.inkpiki.ui.theme.DarkPurple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    // Para enseñar u ocultar las dos contraseñas con el icono del ojo
    var showPassword by remember { mutableStateOf(false) }

    AuthScreenLayout(
        header = {
            Text(
                text = stringResource(R.string.auth_register_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DarkPurple,
                textAlign = TextAlign.Center
            )
        },
        form = {
            OutlinedTextField(
                state = viewModel.userNameState,
                label = { Text(stringResource(R.string.auth_username)) },
                // Texto de ejemplo dentro del campo y su icono a la izquierda
                placeholder = { Text(stringResource(R.string.auth_username_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                lineLimits = TextFieldLineLimits.SingleLine,
                enabled = !viewModel.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                state = viewModel.emailState,
                label = { Text(stringResource(R.string.auth_email)) },
                // Texto de ejemplo dentro del campo y su icono a la izquierda
                placeholder = { Text(stringResource(R.string.auth_email_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                // Teclado con @ para escribir el correo
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                lineLimits = TextFieldLineLimits.SingleLine,
                enabled = !viewModel.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedSecureTextField(
                state = viewModel.passwordState,
                label = { Text(stringResource(R.string.auth_password)) },
                // Texto de ejemplo dentro del campo y su icono a la izquierda
                placeholder = { Text(stringResource(R.string.auth_password_min)) },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                // Icono del ojo a la derecha para ver u ocultar la contraseña
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) stringResource(R.string.auth_hide_password) else stringResource(R.string.auth_show_password)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                enabled = !viewModel.isLoading,
                textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo para repetir la contraseña y comprobar que está bien escrita
            OutlinedSecureTextField(
                state = viewModel.confirmPasswordState,
                label = { Text(stringResource(R.string.auth_confirm_password)) },
                // Texto de ejemplo dentro del campo y su icono a la izquierda
                placeholder = { Text(stringResource(R.string.auth_repeat_password)) },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                // Icono del ojo a la derecha para ver u ocultar la contraseña
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showPassword) stringResource(R.string.auth_hide_password) else stringResource(R.string.auth_show_password)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                enabled = !viewModel.isLoading,
                textObfuscationMode = if (showPassword) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewModel.acceptTerms,
                    onCheckedChange = { viewModel.acceptTerms = it },
                    enabled = !viewModel.isLoading
                )
                Text(
                    text = stringResource(R.string.auth_terms),
                    modifier = Modifier.weight(1f)
                )
            }

            if (viewModel.errorMessage != null) {
                Text(text = viewModel.errorMessage?.asString().orEmpty(), color = Color.Red)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.onRegisterClick(onSuccess = onRegisterSuccess) },
                enabled = !viewModel.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = DarkPurple),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(stringResource(R.string.auth_register))
                }
            }

            TextButton(
                onClick = onBackToLogin,
                enabled = !viewModel.isLoading
            ) {
                Text(stringResource(R.string.auth_go_login), color = DarkPurple)
            }
        }
    )
}
