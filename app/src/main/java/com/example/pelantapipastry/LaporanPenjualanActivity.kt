
package com.example.pelantapipastry

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pelantapipastry.databinding.ActivityLaporanPenjualanBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LaporanPenjualanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaporanPenjualanBinding
    private lateinit var firebaseRepository: FirebaseRepository

    private val formatTanggal = SimpleDateFormat(
        "dd-MM-yyyy HH:mm:ss",
        Locale.getDefault()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLaporanPenjualanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseRepository = FirebaseRepository()

        binding.btnBackLaporan.setOnClickListener {
            finish()
        }

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.setItemActiveIndicatorColor(
            ColorStateList.valueOf(
                Color.parseColor("#FCE8E8")
            )
        )

        bottomNavigation.selectedItemId = R.id.menu_laporan

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.menu_beranda -> {
                    startActivity(
                        Intent(this, MainActivity::class.java)
                    )
                    true
                }

                R.id.menu_inventaris -> {
                    startActivity(
                        Intent(this, ProdukActivity::class.java)
                    )
                    true
                }

                R.id.menu_kasir -> {
                    startActivity(
                        Intent(this, KasirActivity::class.java)
                    )
                    true
                }

                R.id.menu_riwayat -> {
                    startActivity(
                        Intent(this, RiwayatPenjualanActivity::class.java)
                    )
                    true
                }

                R.id.menu_laporan -> true

                else -> false
            }
        }

        tampilkanLaporan()
    }

    override fun onResume() {
        super.onResume()

        if (::binding.isInitialized && ::firebaseRepository.isInitialized) {
            tampilkanLaporan()
        }
    }

    private fun tampilkanLaporan() {

        val formatRupiah =
            NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        // BATAS WAKTU HARI INI
        val awalHari = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val akhirHari = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        // BATAS WAKTU BULAN INI
        val awalBulan = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val akhirBulan = Calendar.getInstance().apply {
            set(
                Calendar.DAY_OF_MONTH,
                getActualMaximum(Calendar.DAY_OF_MONTH)
            )
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        // AMBIL DATA PENJUALAN DARI FIRESTORE
        firebaseRepository.getPenjualan(
            onSuccess = { daftarPenjualan ->

                val penjualanHariIni = daftarPenjualan.filter { penjualan ->
                    val tanggal = runCatching {
                        formatTanggal.parse(penjualan.tanggalTransaksi)
                    }.getOrNull()

                    tanggal != null &&
                            !tanggal.before(awalHari.time) &&
                            !tanggal.after(akhirHari.time)
                }

                val pendapatanHariIni = penjualanHariIni.sumOf {
                    it.totalPembayaran
                }

                binding.tvPendapatanHariIni.text =
                    formatRupiah.format(pendapatanHariIni)

                val penjualanBulanIni = daftarPenjualan.filter { penjualan ->
                    val tanggal = runCatching {
                        formatTanggal.parse(penjualan.tanggalTransaksi)
                    }.getOrNull()

                    tanggal != null &&
                            !tanggal.before(awalBulan.time) &&
                            !tanggal.after(akhirBulan.time)
                }

                val pendapatanBulanIni = penjualanBulanIni.sumOf {
                    it.totalPembayaran
                }

                binding.tvPendapatanBulanIni.text =
                    formatRupiah.format(pendapatanBulanIni)

                // TOTAL TRANSAKSI BULAN INI
                binding.tvTotalTransaksiLaporan.text = getString(
                    R.string.laporan_jumlah_transaksi,
                    penjualanBulanIni.size
                )
            },
            onFailure = { error ->
                Toast.makeText(
                    this,
                    error.message ?: getString(R.string.laporan_gagal),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        // PRODUK TERLARIS
        firebaseRepository.getProdukTerlaris(
            onSuccess = { produkTerlaris ->

                if (produkTerlaris != null) {

                    binding.tvProdukTerlaris.text =
                        produkTerlaris.first

                    binding.tvJumlahProdukTerlaris.visibility =
                        View.VISIBLE

                    binding.tvJumlahProdukTerlaris.text = getString(
                        R.string.laporan_jumlah_terjual,
                        produkTerlaris.second
                    )

                } else {

                    binding.tvProdukTerlaris.text =
                        getString(R.string.laporan_belum_ada)

                    binding.tvJumlahProdukTerlaris.visibility =
                        View.GONE
                }
            },
            onFailure = { error ->
                Toast.makeText(
                    this,
                    error.message ?: getString(R.string.laporan_gagal),
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}
