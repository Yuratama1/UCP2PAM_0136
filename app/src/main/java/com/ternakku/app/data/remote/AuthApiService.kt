package com.ternakku.app.data.remote

import com.ternakku.app.data.model.AuthResponse
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>
}