package com.ternakku.app.data.repository

import com.ternakku.app.data.model.AuthResponse
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.model.RegisterResponse
import com.ternakku.app.data.remote.AuthApiService
import retrofit2.Response

class AuthRepository(
    private val authApiService: AuthApiService
) {

    suspend fun login(
        request: LoginRequest
    ): Response<AuthResponse> {
        return authApiService.login(request)
    }

    suspend fun register(
        request: RegisterRequest
    ): Response<RegisterResponse> {
        return authApiService.register(request)
    }
}