package com.example.pelantapipastry

data class DetailPenjualan(
    val id: Int = 0,
    val penjualanId: Int,
    val produkId: Int,
    val namaProduk: String,
    val hargaSatuan: Double,
    val jumlah: Int,
    val subtotal: Double
)
