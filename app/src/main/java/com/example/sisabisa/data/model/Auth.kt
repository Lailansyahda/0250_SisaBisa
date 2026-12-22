package com.example.sisabisa.data.model

import com.google.gson.annotations.SerializedName

// Data untuk Register
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

// Data untuk Login
data class LoginRequest(
    val email: String,
    val password: String
)

// Data pengguna dari API
data class UserResponse(
    val id: Int,
    val name: String,
    val email: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

// Respons Register dan Login
data class AuthResponse(
    val message: String,
    val user: UserResponse,
    val accessToken: String,
    val refreshToken: String
)

// Data untuk memperbarui Access Token
data class RefreshTokenRequest(
    val refreshToken: String
)

// Respons Refresh Token
data class RefreshTokenResponse(
    val message: String,
    val accessToken: String
)

// Respons pengecekan token
data class MeResponse(
    val message: String,
    val user: UserResponse
)

// Respons error dari API
data class ErrorResponse(
    val message: String
)
