package com.example.ucp2.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject


private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(private val context: Context) {

    private val tokenKey = stringPreferencesKey("jwt_token")

    // Salinan token di memori. Dibutuhkan karena interceptor OkHttp
    // membaca token secara langsung (tidak bisa menunggu DataStore).
    @Volatile
    var cachedToken: String? = null
        private set

    // Dipanggil saat app dibuka: baca token dari DataStore ke memori
    suspend fun loadToken() {
        cachedToken = context.dataStore.data.map { it[tokenKey] }.first()
    }

    suspend fun saveToken(token: String) {
        context.dataStore.edit { it[tokenKey] = token }
        cachedToken = token
    }

    suspend fun clearToken() {
        context.dataStore.edit { it.remove(tokenKey) }
        cachedToken = null
    }

    // Pengecekan token: baca klaim "exp" (detik) dari payload JWT, lalu bandingkan dengan waktu sekarang
    fun isTokenValid(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return false
            val payload = String(
                Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
            )
            val exp = JSONObject(payload).getLong("exp")
            exp > System.currentTimeMillis() / 1000
        } catch (e: Exception) {
            false
        }
    }
}