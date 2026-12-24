package com.example.inkpiki.features.auth.presentation.login

import androidx.compose.ui.res.stringResource
import com.example.inkpiki.R
import androidx.compose.ui.tooling.preview.Preview
import com.example.inkpiki.ui.theme.InkPikiTheme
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
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    // Para enseñar u ocultar la contraseña con el icono del ojo
    var showPassword by remember { mutableStateOf(false) }

    AuthScreenLayout(
        header = {
            Text(
                text = "InkPixi",
                color = DarkPurple,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.auth_welcome),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        form = {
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
                placeholder = { Text(stringResource(R.string.auth_password_hint)) },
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

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = viewModel.errorMessage?.asString().orEmpty(), color = Color.Red)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.onLoginClick(onSuccess = onLoginSuccess) },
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
                    Text(stringResource(R.string.auth_login))
                }
            }

            TextButton(
                onClick = onGoToRegister,
                enabled = !viewModel.isLoading
            ) {
                Text(stringResource(R.string.auth_go_register), color = DarkPurple)
            }
        }
    )
}
@Preview(name = "Móvil vertical", widthDp = 360, heightDp = 780)
@Preview(name = "Móvil pequeño", widthDp = 320, heightDp = 480)
@Preview(name = "Móvil horizontal", widthDp = 780, heightDp = 360)
@Preview(name = "Tablet vertical", widthDp = 800, heightDp = 1280)
@Preview(name = "Tablet horizontal", widthDp = 1280, heightDp = 800)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreenPreview() {
    InkPikiTheme {
        LoginScreen(onLoginSuccess = {}, onGoToRegister = {})
    }
}
