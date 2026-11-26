package com.example.pelantapipastry

data class ItemKeranjang(
    val produk: Produk,
    var jumlah: Int = 1
) {

    // MENGHITUNG SUBTOTAL PRODUK
    val subtotal: Double
        get() = produk.harga * jumlah
}
