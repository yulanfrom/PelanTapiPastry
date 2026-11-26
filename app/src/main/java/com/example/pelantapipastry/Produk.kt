
package com.example.pelantapipastry

data class Produk(
    val id: Int = 0,
    val namaProduk: String = "",
    val kategori: String = "",
    val harga: Double = 0.0,
    val stok: Int = 0,
    val tanggalKadaluarsa: String = "",
    val fotoPath: String? = null
)
