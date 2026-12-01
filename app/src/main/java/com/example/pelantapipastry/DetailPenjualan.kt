
package com.example.pelantapipastry

data class DetailPenjualan(
    val id: Int = 0,
    val penjualanId: Int = 0,
    val produkId: Int = 0,
    val namaProduk: String = "",
    val hargaSatuan: Double = 0.0,
    val jumlah: Int = 0,
    val subtotal: Double = 0.0
)
