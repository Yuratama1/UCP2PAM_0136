package com.ternakku.app.data.model

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>
)

data class HewanDetailResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class DeleteHewanResponse(
    val success: Boolean,
    val message: String
)