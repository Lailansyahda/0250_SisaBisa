package com.example.sisabisa.data.api

import com.example.sisabisa.data.model.AuthResponse
import com.example.sisabisa.data.model.LoginRequest
import com.example.sisabisa.data.model.MeResponse
import com.example.sisabisa.data.model.RefreshTokenRequest
import com.example.sisabisa.data.model.RefreshTokenResponse
import com.example.sisabisa.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("api/auth/me")
    suspend fun getCurrentUser(
        @Header("Authorization") token: String
    ): Response<MeResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequest
    ): Response<RefreshTokenResponse>
}
