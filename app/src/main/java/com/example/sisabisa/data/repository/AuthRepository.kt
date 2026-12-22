
package com.example.sisabisa.data.repository

import com.example.sisabisa.data.api.RetrofitClient
import com.example.sisabisa.data.model.LoginRequest
import com.example.sisabisa.data.model.RegisterRequest
import com.example.sisabisa.data.model.RefreshTokenRequest

class AuthRepository {

    private val authApi = RetrofitClient.authApi

    // Registrasi pengguna
    suspend fun register(
        name: String,
        email: String,
        password: String
    ) = authApi.register(
        RegisterRequest(name, email, password)
    )

    // Login pengguna
    suspend fun login(
        email: String,
        password: String
    ) = authApi.login(
        LoginRequest(email, password)
    )

    // Memeriksa pengguna yang sedang login
    suspend fun getCurrentUser(
        accessToken: String
    ) = authApi.getCurrentUser(
        "Bearer $accessToken"
    )

    // Memperbarui access token
    suspend fun refreshToken(
        refreshToken: String
    ) = authApi.refreshToken(
        RefreshTokenRequest(refreshToken)
    )
}
