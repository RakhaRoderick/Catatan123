package com.rakha.catatanku123.data

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserData(
    val id: String = "",
    val email: String = "",
    val nama: String = ""
)

@Serializable
data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserData? = null,
    val error: String? = null
)