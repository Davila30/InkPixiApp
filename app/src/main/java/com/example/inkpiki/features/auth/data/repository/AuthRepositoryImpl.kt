package com.example.inkpiki.features.auth.data.repository

import com.example.inkpiki.features.auth.data.AuthRemoteDatasource
import com.example.inkpiki.features.auth.data.UserSession
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Implementar las operaciones apoyandose en los datasources
 */
class AuthRepositoryImpl
    @Inject constructor(
        private val remote: AuthRemoteDatasource,
    ): AuthRepository  {
    override val user: Flow<Result<UserSession>>
        get() = TODO("Not yet implemented")

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ) {
        TODO("Not yet implemented")
    }

    override suspend fun login(email: String, password: String) {
        TODO("Not yet implemented")
    }

    override suspend fun logout() {
        TODO("Not yet implemented")
    }
}