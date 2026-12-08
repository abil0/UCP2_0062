package com.example.ucp2


import android.app.Application
import android.content.Context
import com.example.ucp2.data.api.ApiService
import com.example.ucp2.data.api.RetrofitClient
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.repository.AuthRepository

// Tempat membuat objek yang dipakai bersama (satu instance untuk seluruh app)
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    val apiService: ApiService = RetrofitClient.createApiService { tokenManager.cachedToken }
    val authRepository = AuthRepository(apiService, tokenManager)
}

class TernakKUApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}