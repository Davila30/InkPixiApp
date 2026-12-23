package com.example.inkpiki.features.auth.data.repository

import com.example.inkpiki.features.auth.data.UserSession
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val user: StateFlow<Result<UserSession>>
    suspend fun register(username: String, email: String, password: String): Result<UserSession>
    suspend fun login(email: String, password: String): Result<UserSession>
    suspend fun logout()
}
