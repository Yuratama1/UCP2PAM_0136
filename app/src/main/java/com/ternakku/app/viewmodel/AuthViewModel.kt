package com.ternakku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.remote.ApiClient
import com.ternakku.app.data.remote.AuthApiService
import com.ternakku.app.data.repository.AuthRepository
import kotlinx.coroutines.launch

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

    var registerSuccess by mutableStateOf(false)
        private set

    var authToken by mutableStateOf<String?>(null)
        private set

    var username by mutableStateOf<String?>(null)
        private set

    // Proses Login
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

    // Proses Register
    fun register(
        username: String,
        email: String,
        password: String
    ) {
        when {
            username.isBlank() ->
                errorMessage = "Username wajib diisi"

            username.trim().length < 3 ->
                errorMessage = "Username minimal 3 karakter"

            email.isBlank() ->
                errorMessage = "Email wajib diisi"

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches() ->
                errorMessage = "Format email tidak valid"

            password.isBlank() ->
                errorMessage = "Password wajib diisi"

            password.length < 8 ->
                errorMessage = "Password minimal 8 karakter"

            else -> {
                viewModelScope.launch {
                    isLoading = true
                    errorMessage = null
                    registerSuccess = false

                    try {
                        val response = repository.register(
                            RegisterRequest(
                                username = username.trim(),
                                email = email.trim(),
                                password = password
                            )
                        )

                        if (response.isSuccessful) {
                            val result = response.body()

                            if (result != null) {
                                this@AuthViewModel.username =
                                    result.data.username
                                registerSuccess = true
                            } else {
                                errorMessage = "Respons server kosong"
                            }
                        } else {
                            errorMessage = when (response.code()) {
                                400 -> "Username atau email sudah digunakan"
                                else -> "Registrasi gagal (${response.code()})"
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
    }
}