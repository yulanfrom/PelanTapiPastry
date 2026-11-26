package com.example.pelantapipastry

data class RiwayatStok(
    val id: Int = 0,
    val produkId: Int,
    val namaProduk: String,
    val jenisTransaksi: String,
    val jumlah: Int,
    val tanggal: String
)
