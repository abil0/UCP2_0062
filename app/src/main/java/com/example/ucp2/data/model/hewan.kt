package com.example.ucp2.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?, // format "YYYY-MM-DD", bisa null
    val harga: Int,
    val status: String,                                          // "tersedia" atau "terjual"
    val createdAt: String? = null,
    val updatedAt: String? = null
)

// Body yang dikirim saat Tambah (POST) dan Edit (PUT)
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)