package com.example.inkpiki.features.auth.data

import dagger.Binds
import dagger.Lazy
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class UserSession(
    val id: Int,
    val username: String,
    val email: String,
    val token: String
)

interface AuthRemoteDatasource {
    val user: Flow<Result<UserSession>>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun register(username: String, email: String, password: String): Result<UserSession>
    fun logout()
}

@Singleton
class InkPixiAuthRemoteDatasource @Inject constructor(
    private val api: Lazy<InkPixiAuthApi>
) : AuthRemoteDatasource {

    private val _user = MutableStateFlow<Result<UserSession>>(
        Result.failure(Exception("No autenticado"))
    )
    override val user: Flow<Result<UserSession>> = _user.asStateFlow()

    override suspend fun login(email: String, password: String): Result<UserSession> {
        return try {
            val response = api.get().login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val session = UserSession(
                    id = body.user.id,
                    username = body.user.username,
                    email = body.user.email,
                    token = body.accessToken
                )
                val result = Result.success(session)
                _user.value = result
                result
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Credenciales incorrectas")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servidor"))
        }
    }

    override suspend fun register(username: String, email: String, password: String): Result<UserSession> {
        return try {
            val response = api.get().register(RegisterRequest(username.trim(), email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val session = UserSession(
                    id = body.user.id,
                    username = body.user.username,
                    email = body.user.email,
                    token = body.accessToken
                )
                val result = Result.success(session)
                _user.value = result
                result
            } else {
                val msg = parseErrorMessage(response.errorBody()?.string(), "Error al registrar usuario")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception("No se pudo conectar con el servidor"))
        }
    }

    override fun logout() {
        _user.value = Result.failure(Exception("Sesión cerrada"))
    }

    private fun parseErrorMessage(errorJson: String?, fallback: String): String {
        return try {
            if (errorJson.isNullOrBlank()) fallback
            else JSONObject(errorJson).optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRemoteDatasource(
        impl: InkPixiAuthRemoteDatasource
    ): AuthRemoteDatasource
}