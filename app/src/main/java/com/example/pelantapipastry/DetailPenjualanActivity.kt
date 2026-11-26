
package com.example.pelantapipastry

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pelantapipastry.databinding.ActivityDetailPenjualanBinding
import java.text.NumberFormat
import java.util.Locale

class DetailPenjualanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailPenjualanBinding
    private lateinit var firebaseRepository: FirebaseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseRepository = FirebaseRepository()

        binding.btnBackDetailPenjualan.setOnClickListener {
            finish()
        }

        binding.rvDetailProdukPenjualan.layoutManager =
            LinearLayoutManager(this)

        tampilkanDetailTransaksi()
    }

    // MENAMPILKAN DETAIL TRANSAKSI
    private fun tampilkanDetailTransaksi() {

        val idPenjualan = intent.getIntExtra("id_penjualan", -1)

        if (idPenjualan <= 0) {
            Toast.makeText(
                this,
                getString(R.string.detail_penjualan_gagal),
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        val formatRupiah = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        // MENAMPILKAN INFORMASI TRANSAKSI
        binding.tvDetailNomorTransaksi.text =
            intent.getStringExtra("nomor_transaksi") ?: "-"

        binding.tvDetailTanggalTransaksi.text =
            intent.getStringExtra("tanggal_transaksi") ?: "-"

        binding.tvDetailTotalPembayaran.text =
            formatRupiah.format(
                intent.getDoubleExtra("total_pembayaran", 0.0)
            )

        binding.tvDetailUangDiterima.text =
            formatRupiah.format(
                intent.getDoubleExtra("uang_diterima", 0.0)
            )

        binding.tvDetailKembalian.text =
            formatRupiah.format(
                intent.getDoubleExtra("kembalian", 0.0)
            )

        // AMBIL DETAIL PRODUK DARI FIRESTORE
        firebaseRepository.getDetailPenjualan(
            idPenjualan = idPenjualan,
            onSuccess = { daftarDetail ->

                if (daftarDetail.isEmpty()) {

                    binding.tvDetailProdukKosong.visibility =
                        View.VISIBLE

                    binding.rvDetailProdukPenjualan.visibility =
                        View.GONE

                } else {

                    binding.tvDetailProdukKosong.visibility =
                        View.GONE

                    binding.rvDetailProdukPenjualan.visibility =
                        View.VISIBLE

                    binding.rvDetailProdukPenjualan.adapter =
                        DetailPenjualanAdapter(daftarDetail)
                }
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    error.message
                        ?: getString(R.string.detail_penjualan_gagal),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}
