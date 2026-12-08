package com.example.ucp2.data.api

import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class ApiException(message: String, val code: Int? = null) : Exception(message)

// Membungkus pemanggilan API: hasilnya Result.success(body) atau Result.failure(ApiException)
suspend fun <T> safeApiCall(call: suspend () -> Response<T>): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Result.success(body)
            else Result.failure(ApiException("Response dari server kosong", response.code()))
        } else {
            Result.failure(parseError(response))
        }
    } catch (e: CancellationException) {
        throw e // jangan ditelan, supaya coroutine bisa dibatalkan normal
    } catch (e: JsonParseException) {
        Result.failure(ApiException("Format data dari server tidak valid"))
    } catch (e: SocketTimeoutException) {
        Result.failure(ApiException("Koneksi ke server terlalu lama, coba lagi"))
    } catch (e: IOException) {
        Result.failure(ApiException("Tidak dapat terhubung ke server. Periksa koneksi internet kamu"))
    } catch (e: Exception) {
        Result.failure(ApiException("Terjadi kesalahan: ${e.message}"))
    }
}

private fun parseError(response: Response<*>): ApiException {
    val code = response.code()
    val backendMessage = extractMessage(response.errorBody()?.string())

    val message = when (code) {
        400 -> backendMessage ?: "Data yang dikirim tidak valid"
        401 -> backendMessage ?: "Kamu belum login atau sesi tidak valid"
        403 -> "Sesi telah berakhir, silakan login kembali"
        404 -> backendMessage ?: "Data tidak ditemukan"
        in 500..599 -> "Terjadi kesalahan pada server, coba lagi nanti"
        else -> backendMessage ?: "Terjadi kesalahan (kode $code)"
    }
    return ApiException(message, code)
}

// Backend punya 2 format error: {"message": "..."} dan {"errors":[{"msg":"..."}]}
private fun extractMessage(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return try {
        val obj = JsonParser.parseString(raw).asJsonObject
        when {
            obj.has("message") && !obj.get("message").isJsonNull ->
                obj.get("message").asString
            obj.has("errors") && obj.get("errors").isJsonArray ->
                obj.getAsJsonArray("errors").firstOrNull()?.asJsonObject?.get("msg")?.asString
            else -> null
        }
    } catch (e: Exception) {
        null // body bukan JSON (misalnya HTML), pakai pesan bawaan
    }
}