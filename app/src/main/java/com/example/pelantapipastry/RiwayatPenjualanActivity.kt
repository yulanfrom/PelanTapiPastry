
package com.example.pelantapipastry

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pelantapipastry.databinding.ActivityRiwayatPenjualanBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class RiwayatPenjualanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRiwayatPenjualanBinding
    private lateinit var firebaseRepository: FirebaseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRiwayatPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseRepository = FirebaseRepository()

        binding.btnBackRiwayatPenjualan.setOnClickListener {
            finish()
        }

        binding.rvRiwayatPenjualan.layoutManager =
            LinearLayoutManager(this)

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.setItemActiveIndicatorColor(
            ColorStateList.valueOf(
                Color.parseColor("#FCE8E8")
            )
        )

        // Tandai Riwayat sebagai halaman aktif
        bottomNavigation.selectedItemId = R.id.menu_riwayat

        // Navigasi lima menu
        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.menu_beranda -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }

                R.id.menu_inventaris -> {
                    startActivity(Intent(this, ProdukActivity::class.java))
                    true
                }

                R.id.menu_kasir -> {
                    startActivity(Intent(this, KasirActivity::class.java))
                    true
                }

                R.id.menu_riwayat -> true

                R.id.menu_laporan -> {
                    startActivity(
                        Intent(this, LaporanPenjualanActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }
    }

    // MENGAMBIL RIWAYAT PENJUALAN DARI FIRESTORE
    private fun tampilkanRiwayatPenjualan() {

        firebaseRepository.getPenjualan(
            onSuccess = { daftarPenjualan ->

                binding.tvJumlahRiwayatPenjualan.text =
                    "${daftarPenjualan.size} transaksi"

                if (daftarPenjualan.isEmpty()) {

                    binding.tvRiwayatPenjualanKosong.visibility =
                        View.VISIBLE

                    binding.rvRiwayatPenjualan.visibility =
                        View.GONE

                } else {

                    binding.tvRiwayatPenjualanKosong.visibility =
                        View.GONE

                    binding.rvRiwayatPenjualan.visibility =
                        View.VISIBLE

                    binding.rvRiwayatPenjualan.adapter =
                        RiwayatPenjualanAdapter(daftarPenjualan) { penjualan ->

                            val intent = Intent(
                                this,
                                DetailPenjualanActivity::class.java
                            ).apply {
                                putExtra("id_penjualan", penjualan.id)
                                putExtra(
                                    "nomor_transaksi",
                                    penjualan.nomorTransaksi
                                )
                                putExtra(
                                    "tanggal_transaksi",
                                    penjualan.tanggalTransaksi
                                )
                                putExtra(
                                    "total_pembayaran",
                                    penjualan.totalPembayaran
                                )
                                putExtra(
                                    "uang_diterima",
                                    penjualan.uangDiterima
                                )
                                putExtra(
                                    "kembalian",
                                    penjualan.kembalian
                                )
                            }

                            startActivity(intent)
                        }
                }
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    error.message
                        ?: getString(R.string.riwayat_penjualan_gagal),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    override fun onResume() {
        super.onResume()

        if (::firebaseRepository.isInitialized) {
            tampilkanRiwayatPenjualan()
        }
    }
}
