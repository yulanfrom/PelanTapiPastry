
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class DetailProdukActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository
    private var idProduk: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_produk)

        firebaseRepository = FirebaseRepository()

        val btnBack = findViewById<ImageButton>(R.id.btnBackDetail)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        idProduk = intent.getIntExtra("id_produk", -1)

        if (idProduk == -1) {
            Toast.makeText(
                this,
                getString(R.string.pesan_id_produk_tidak_valid),
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        val btnEdit = findViewById<MaterialButton>(R.id.btnEditDetail)

        btnEdit.setOnClickListener {
            val intent = Intent(
                this,
                TambahProdukActivity::class.java
            )

            intent.putExtra("id_produk", idProduk)
            startActivity(intent)
        }

        tampilkanDetailProduk()
    }

    // MENAMPILKAN DETAIL PRODUK DARI FIRESTORE
    private fun tampilkanDetailProduk() {

        firebaseRepository.getProdukById(
            idProduk,
            onSuccess = { produk ->

                if (produk == null) {
                    Toast.makeText(
                        this,
                        getString(R.string.pesan_data_produk_tidak_ditemukan),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@getProdukById
                }

                val ivFoto = findViewById<ImageView>(
                    R.id.ivDetailFotoProduk
                )

                val tvNama = findViewById<TextView>(
                    R.id.tvDetailNama
                )

                val tvKategori = findViewById<TextView>(
                    R.id.tvDetailKategori
                )

                val tvHarga = findViewById<TextView>(
                    R.id.tvDetailHarga
                )

                val tvStok = findViewById<TextView>(
                    R.id.tvDetailStok
                )

                val tvKadaluarsa = findViewById<TextView>(
                    R.id.tvDetailKadaluarsa
                )

                // MENAMPILKAN FOTO PRODUK
                val fotoPath = produk.fotoPath

                Glide.with(this).clear(ivFoto)

                ivFoto.setImageResource(R.drawable.img_croissant)

                if (!fotoPath.isNullOrEmpty()) {
                    try {
                        when {

                            // FOTO BASE64 DARI FIRESTORE
                            fotoPath.startsWith("data:image/") -> {
                                val bagianBase64 =
                                    fotoPath.substringAfter(",")

                                val fotoBytes = Base64.decode(
                                    bagianBase64,
                                    Base64.DEFAULT
                                )

                                Glide.with(this)
                                    .load(fotoBytes)
                                    .placeholder(R.drawable.img_croissant)
                                    .error(R.drawable.img_croissant)
                                    .into(ivFoto)
                            }

                            // FOTO URL ONLINE
                            fotoPath.startsWith("https://") -> {
                                Glide.with(this)
                                    .load(fotoPath)
                                    .placeholder(R.drawable.img_croissant)
                                    .error(R.drawable.img_croissant)
                                    .into(ivFoto)
                            }

                            // FOTO LOKAL
                            else -> {
                                val fileFoto = File(fotoPath)

                                if (fileFoto.exists()) {
                                    Glide.with(this)
                                        .load(fileFoto)
                                        .placeholder(R.drawable.img_croissant)
                                        .error(R.drawable.img_croissant)
                                        .into(ivFoto)
                                }
                            }
                        }
                    } catch (e: Exception) {
                        ivFoto.setImageResource(
                            R.drawable.img_croissant
                        )
                    }
                }

                // FORMAT HARGA RUPIAH
                val formatRupiah = NumberFormat.getCurrencyInstance(
                    Locale("id", "ID")
                )

                tvNama.text = produk.namaProduk
                tvKategori.text = produk.kategori
                tvHarga.text = formatRupiah.format(produk.harga)

                tvStok.text = getString(
                    R.string.format_stok_pcs,
                    produk.stok
                )

                tvKadaluarsa.text = produk.tanggalKadaluarsa
            },
            onFailure = { error ->
                Toast.makeText(
                    this,
                    "Gagal memuat detail produk: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // MEMPERBARUI DETAIL KETIKA KEMBALI DARI HALAMAN EDIT
    override fun onResume() {
        super.onResume()

        if (::firebaseRepository.isInitialized && idProduk != -1) {
            tampilkanDetailProduk()
        }
    }
}
