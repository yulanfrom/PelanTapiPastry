
package com.example.pelantapipastry

data class Penjualan(
    val id: Int = 0,
    val nomorTransaksi: String = "",
    val tanggalTransaksi: String = "",
    val totalPembayaran: Double = 0.0,
    val uangDiterima: Double = 0.0,
    val kembalian: Double = 0.0
)
