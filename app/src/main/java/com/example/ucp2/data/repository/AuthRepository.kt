package com.example.ucp2.data.repository

import com.example.ucp2.data.api.ApiService
import com.example.ucp2.data.api.safeApiCall
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {

    // Login ke backend; jika berhasil token langsung disimpan
    suspend fun login(email: String, password: String): Result<LoginResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        result.onSuccess { tokenManager.saveToken(it.token) }
        return result
    }

    // Dipanggil saat app dibuka: true jika ada token dan belum kedaluwarsa
    suspend fun hasValidSession(): Boolean {
        tokenManager.loadToken()
        val valid = tokenManager.isTokenValid(tokenManager.cachedToken)
        if (!valid) tokenManager.clearToken() // token kedaluwarsa/rusak dibuang
        return valid
    }

    suspend fun clearSession() = tokenManager.clearToken()
}