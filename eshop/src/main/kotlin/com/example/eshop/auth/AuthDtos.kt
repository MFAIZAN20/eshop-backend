package com.example.eshop.auth

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val roles: List<String> = listOf("ROLE_USER")
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val userId: Long,
    val email: String,
    val name: String,
    val roles: List<String>
)
