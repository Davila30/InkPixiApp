package com.example.inkpiki.features.auth.data.repository

import com.example.inkpiki.features.auth.data.AuthRemoteDatasource
import com.example.inkpiki.features.auth.data.UserSession
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val remote: AuthRemoteDatasource
) : AuthRepository {
    // Una sola fuente de verdad: no duplicamos ni el usuario ni el token.
    override val user: StateFlow<Result<UserSession>> = remote.user

    override suspend fun register(username: String, email: String, password: String): Result<UserSession> =
        remote.register(username, email, password)

    override suspend fun login(email: String, password: String): Result<UserSession> =
        remote.login(email, password)

    override suspend fun logout() {
        remote.logout()
    }
}
