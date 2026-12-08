package com.example.ucp2.ui.screen

import java.util.Locale

// 25000000 -> "Rp 25.000.000"
fun formatRupiah(harga: Int): String =
    "Rp " + String.format(Locale("id", "ID"), "%,d", harga)

// "tersedia" -> "Tersedia"
fun formatStatus(status: String): String =
    status.replaceFirstChar { it.uppercase() }