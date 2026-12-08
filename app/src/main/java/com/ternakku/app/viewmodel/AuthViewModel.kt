package com.ternakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.remote.ApiClient
import com.ternakku.app.data.remote.AuthApiService
import com.ternakku.app.data.repository.AuthRepository
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class AuthViewModel : ViewModel() {

    private val apiService = ApiClient.retrofit
        .create(AuthApiService::class.java)

    private val repository = AuthRepository(apiService)

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var loginSuccess by mutableStateOf(false)
        private set

    var authToken by mutableStateOf<String?>(null)
        private set

    var username by mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            loginSuccess = false

            try {
                val response = repository.login(
                    LoginRequest(
                        email = email.trim(),
                        password = password
                    )
                )

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        authToken = result.token
                        username = result.user.username
                        loginSuccess = true
                    } else {
                        errorMessage = "Respons server kosong"
                    }
                } else {
                    errorMessage = when (response.code()) {
                        401 -> "Email atau password salah"
                        else -> "Login gagal (${response.code()})"
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Tidak dapat terhubung ke server"
            } finally {
                isLoading = false
            }
        }
    }
}