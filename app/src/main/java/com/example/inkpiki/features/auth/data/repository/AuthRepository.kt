package com.example.inkpiki.features.auth.data.repository

import com.example.inkpiki.features.auth.data.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val user: Flow<Result<UserSession>>
    suspend fun register(username: String, email: String, password: String)
    suspend fun login(email: String, password: String)
    suspend fun logout()
}