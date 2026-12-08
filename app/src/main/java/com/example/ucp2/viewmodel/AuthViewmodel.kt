package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.api.ApiException
import com.example.ucp2.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    // null = sedang mengecek sesi, true = sudah login, false = belum login
    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            _isLoggedIn.value = repository.hasValidSession()
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        if (_loginState.value is UiState.Loading) return

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repository.login(email.trim(), password).fold(
                onSuccess = {
                    _loginState.value = UiState.Success(Unit)
                    _isLoggedIn.value = true
                },
                onFailure = { e ->
                    _loginState.value = UiState.Error(
                        e.message ?: "Login gagal",
                        (e as? ApiException)?.code
                    )
                }
            )
        }
    }

    fun resetLoginState() {
        if (_loginState.value is UiState.Error) _loginState.value = UiState.Idle
    }

    // Dipakai di Tahap 7/8: saat backend membalas 403 (token kedaluwarsa) atau 401
    fun onSessionExpired() {
        viewModelScope.launch {
            repository.clearSession()
            _loginState.value = UiState.Error("Sesi telah berakhir, silakan login kembali", 403)
            _isLoggedIn.value = false
        }
    }
}