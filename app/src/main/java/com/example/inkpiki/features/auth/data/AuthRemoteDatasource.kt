package com.example.inkpiki.features.auth.data

import com.example.inkpiki.R
import com.example.inkpiki.core.localization.LocalizedException
import dagger.Lazy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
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
    val user: StateFlow<Result<UserSession>>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun register(username: String, email: String, password: String): Result<UserSession>
    fun logout()
}

@Singleton
class InkPixiAuthRemoteDatasource @Inject constructor(
    private val api: Lazy<InkPixiAuthApi>
) : AuthRemoteDatasource {

    private val _user = MutableStateFlow<Result<UserSession>>(
        Result.failure(LocalizedException(R.string.error_not_authenticated))
    )
    override val user: StateFlow<Result<UserSession>> = _user.asStateFlow()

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
                val detail = parseErrorMessage(response.errorBody()?.string())
                Result.failure(LocalizedException(R.string.error_credentials, detail = detail))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(LocalizedException(R.string.error_network))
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
                val detail = parseErrorMessage(response.errorBody()?.string())
                Result.failure(LocalizedException(R.string.error_register, detail = detail))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(LocalizedException(R.string.error_network))
        }
    }

    override fun logout() {
        _user.value = Result.failure(LocalizedException(R.string.error_logged_out))
    }

    private fun parseErrorMessage(errorJson: String?): String? {
        return try {
            if (errorJson.isNullOrBlank()) null
            else JSONObject(errorJson).optString("message").ifBlank { null }
        } catch (_: Exception) {
            null
        }
    }
}
