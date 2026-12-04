package com.example.inkpiki.features.auth.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface InkPixiAuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>
}

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    val accessToken: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val email: String,
    val username: String,
    val fullName: String,
    val avatarUrl: String?
)