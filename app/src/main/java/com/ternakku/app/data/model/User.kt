package com.ternakku.app.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val message: String,
    val token: String,
    val user: User
)

data class User(
    val id: String,
    val username: String,
    val email: String? = null
)

data class RegisterResponse(
    val message: String,
    val data: User
)