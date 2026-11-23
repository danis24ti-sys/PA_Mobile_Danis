package com.example.projeklaundry_danis.data.model

data class OrderModel(
    val id: Int? = null,
    val nama_pelanggan: String,
    val jenis_layanan: String,
    val berat_kg: Float,
    val total_harga: Int,
    val status: String
)
