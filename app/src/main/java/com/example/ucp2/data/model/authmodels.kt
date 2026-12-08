package com.example.ucp2.data.model


data class LoginRequest(
    val email: String,      // backend login memakai EMAIL, bukan username
    val password: String
)

data class UserInfo(
    val id: String,
    val username: String
)

data class LoginResponse(
    val message: String?,
    val token: String,
    val user: UserInfo
)