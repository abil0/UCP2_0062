package com.example.ucp2

import android.app.Application
import android.content.Context
import com.example.ucp2.data.api.ApiService
import com.example.ucp2.data.api.RetrofitClient
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.HewanRepository

class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    val apiService: ApiService = RetrofitClient.createApiService { tokenManager.cachedToken }
    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService)
}

class TernakKUApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}