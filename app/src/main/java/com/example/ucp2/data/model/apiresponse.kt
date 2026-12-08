package com.example.ucp2.data.model

// GET /hewan
data class HewanListResponse(
    val success: Boolean,
    val message: String?,
    val data: List<Hewan>
)

// GET /hewan/:id, POST /hewan, PUT /hewan/:id
data class HewanDetailResponse(
    val success: Boolean,
    val message: String?,
    val data: Hewan
)

// DELETE /hewan/:id
data class MessageResponse(
    val success: Boolean,
    val message: String?
)