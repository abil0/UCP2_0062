package com.example.ucp2.data.repository

import com.example.ucp2.data.api.ApiService
import com.example.ucp2.data.api.safeApiCall
import com.example.ucp2.data.model.Hewan
import com.example.ucp2.data.model.HewanRequest

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Hewan>> =
        safeApiCall { api.getHewanList() }.map { it.data }

    suspend fun getById(id: Int): Result<Hewan> =
        safeApiCall { api.getHewanById(id) }.map { it.data }

    suspend fun create(request: HewanRequest): Result<Hewan> =
        safeApiCall { api.createHewan(request) }.map { it.data }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan> =
        safeApiCall { api.updateHewan(id, request) }.map { it.data }

    suspend fun delete(id: Int): Result<String> =
        safeApiCall { api.deleteHewan(id) }.map { it.message ?: "Data hewan berhasil dihapus" }
}