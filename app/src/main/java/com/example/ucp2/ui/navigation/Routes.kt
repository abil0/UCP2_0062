package com.example.ucp2.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val KATALOG = "katalog"
    const val TAMBAH = "tambah"
    const val DETAIL = "detail/{id}"
    const val EDIT = "edit/{id}"

    fun detail(id: Int) = "detail/$id"
    fun edit(id: Int) = "edit/$id"
}