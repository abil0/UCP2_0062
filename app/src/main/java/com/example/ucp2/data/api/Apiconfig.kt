package com.example.ucp2.data.api

object ApiConfig {
    // Emulator: 10.0.2.2 = localhost laptop.
    // HP fisik: ganti dengan IP LAN laptop, contoh "http://192.168.1.10:3000/api/v1/"
    // Harus diakhiri "/" (syarat Retrofit).
    const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
}