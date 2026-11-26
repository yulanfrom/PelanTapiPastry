
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.NumberFormat
import java.util.Locale

class KasirActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository

    private lateinit var rvProduk: RecyclerView
    private lateinit var rvKeranjang: RecyclerView

    private lateinit var etCariProduk: EditText

    private lateinit var tvProdukKosong: TextView
    private lateinit var tvKeranjangKosong: TextView
    private lateinit var tvJumlahItem: TextView
    private lateinit var tvTotalBelanja: TextView

    private lateinit var btnLanjutPembayaran: MaterialButton

    private lateinit var adapterProduk: ProdukKasirAdapter
    private lateinit var adapterKeranjang: KeranjangAdapter

    private var semuaProduk = arrayListOf<Produk>()

    private val daftarKeranjang = arrayListOf<ItemKeranjang>()

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    // MENERIMA HASIL PEMBAYARAN
    private val pembayaranLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {
                daftarKeranjang.clear()
                adapterKeranjang.notifyDataSetChanged()
                perbaruiTampilanKeranjang()
            }

            // Muat ulang stok dari Firestore
            muatProduk()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        firebaseRepository = FirebaseRepository()

        // INISIALISASI KOMPONEN
        rvProduk = findViewById(R.id.rvProdukKasir)
        rvKeranjang = findViewById(R.id.rvKeranjang)

        etCariProduk = findViewById(R.id.etCariProdukKasir)

        tvProdukKosong = findViewById(R.id.tvProdukKasirKosong)
        tvKeranjangKosong = findViewById(R.id.tvKeranjangKosong)
        tvJumlahItem = findViewById(R.id.tvJumlahItemKasir)
        tvTotalBelanja = findViewById(R.id.tvTotalBelanjaKasir)

        btnLanjutPembayaran =
            findViewById(R.id.btnLanjutPembayaran)

        // TOMBOL KEMBALI
        val btnBack = findViewById<ImageButton>(R.id.btnBackKasir)

        btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.setItemActiveIndicatorColor(
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#FCE8E8")
            )
        )

        bottomNavigation.selectedItemId = R.id.menu_kasir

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

                R.id.menu_kasir -> true

                R.id.menu_riwayat -> {
                    startActivity(
                        Intent(this, RiwayatPenjualanActivity::class.java)
                    )
                    true
                }

                R.id.menu_laporan -> {
                    startActivity(
                        Intent(this, LaporanPenjualanActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }

        // LAYOUT MANAGER
        rvProduk.layoutManager = LinearLayoutManager(this)
        rvKeranjang.layoutManager = LinearLayoutManager(this)

        // ADAPTER PRODUK
        adapterProduk = ProdukKasirAdapter(
            ArrayList()
        ) { produk ->
            tambahKeKeranjang(produk)
        }

        rvProduk.adapter = adapterProduk

        // ADAPTER KERANJANG
        adapterKeranjang = KeranjangAdapter(
            daftarKeranjang
        ) {
            perbaruiTampilanKeranjang()
        }

        rvKeranjang.adapter = adapterKeranjang

        // TAMPILKAN DATA AWAL
        tampilkanProduk()
        perbaruiTampilanKeranjang()

        // AMBIL PRODUK DARI FIRESTORE
        muatProduk()

        // PENCARIAN PRODUK
        etCariProduk.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterProduk(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // TOMBOL LANJUT PEMBAYARAN
        btnLanjutPembayaran.setOnClickListener {

            if (daftarKeranjang.isEmpty()) {
                return@setOnClickListener
            }

            bukaHalamanPembayaran()
        }
    }

    // MEMUAT PRODUK DARI FIRESTORE
    private fun muatProduk() {

        firebaseRepository.getProduk(
            onSuccess = { daftarProduk ->

                semuaProduk = ArrayList(daftarProduk)

                filterProduk(etCariProduk.text.toString())
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    "Gagal memuat produk: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // MENAMPILKAN DAFTAR PRODUK
    private fun tampilkanProduk() {

        adapterProduk.updateData(ArrayList(semuaProduk))

        if (semuaProduk.isEmpty()) {

            rvProduk.visibility = android.view.View.GONE
            tvProdukKosong.visibility = android.view.View.VISIBLE
            tvProdukKosong.text = getString(R.string.belum_ada_produk)

        } else {

            rvProduk.visibility = android.view.View.VISIBLE
            tvProdukKosong.visibility = android.view.View.GONE
        }
    }

    // PENCARIAN PRODUK
    private fun filterProduk(keyword: String) {

        val hasilFilter = semuaProduk.filter { produk ->

            produk.namaProduk.contains(
                keyword.trim(),
                ignoreCase = true
            )
        }

        adapterProduk.updateData(ArrayList(hasilFilter))

        if (hasilFilter.isEmpty()) {

            rvProduk.visibility = android.view.View.GONE
            tvProdukKosong.visibility = android.view.View.VISIBLE

            tvProdukKosong.text = if (semuaProduk.isEmpty()) {
                getString(R.string.belum_ada_produk)
            } else {
                getString(R.string.kasir_produk_tidak_ditemukan)
            }

        } else {

            rvProduk.visibility = android.view.View.VISIBLE
            tvProdukKosong.visibility = android.view.View.GONE
        }
    }

    // MENAMBAHKAN PRODUK KE KERANJANG
    private fun tambahKeKeranjang(produk: Produk) {

        if (produk.stok <= 0) {
            Toast.makeText(
                this,
                "Stok produk habis",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val itemLama = daftarKeranjang.find {
            it.produk.id == produk.id
        }

        if (itemLama != null) {

            if (itemLama.jumlah < produk.stok) {

                itemLama.jumlah++

            } else {

                Toast.makeText(
                    this,
                    getString(R.string.kasir_stok_maksimal_keranjang),
                    Toast.LENGTH_SHORT
                ).show()

                return
            }

        } else {

            daftarKeranjang.add(
                ItemKeranjang(
                    produk = produk,
                    jumlah = 1
                )
            )
        }

        adapterKeranjang.notifyDataSetChanged()
        perbaruiTampilanKeranjang()

        Toast.makeText(
            this,
            getString(
                R.string.kasir_produk_ditambahkan,
                produk.namaProduk
            ),
            Toast.LENGTH_SHORT
        ).show()
    }

    // MEMPERBARUI JUMLAH ITEM DAN TOTAL BELANJA
    private fun perbaruiTampilanKeranjang() {

        val jumlahItem = daftarKeranjang.sumOf {
            it.jumlah
        }

        val totalBelanja = daftarKeranjang.sumOf {
            it.subtotal
        }

        tvJumlahItem.text = getString(
            R.string.format_jumlah_item_kasir,
            jumlahItem
        )

        tvTotalBelanja.text = formatRupiah.format(totalBelanja)

        // TAMPILKAN KONDISI KERANJANG
        if (daftarKeranjang.isEmpty()) {

            rvKeranjang.visibility = android.view.View.GONE
            tvKeranjangKosong.visibility = android.view.View.VISIBLE

        } else {

            rvKeranjang.visibility = android.view.View.VISIBLE
            tvKeranjangKosong.visibility = android.view.View.GONE
        }

        // TOMBOL AKTIF JIKA KERANJANG TIDAK KOSONG
        btnLanjutPembayaran.isEnabled =
            daftarKeranjang.isNotEmpty()

        if (::adapterKeranjang.isInitialized) {
            adapterKeranjang.notifyDataSetChanged()
        }
    }

    // MEMBUKA HALAMAN PEMBAYARAN
    private fun bukaHalamanPembayaran() {

        val intent = Intent(
            this,
            PembayaranActivity::class.java
        )

        // DATA ID PRODUK
        intent.putExtra(
            PembayaranActivity.EXTRA_PRODUK_ID,
            daftarKeranjang.map {
                it.produk.id
            }.toIntArray()
        )

        // DATA NAMA PRODUK
        intent.putStringArrayListExtra(
            PembayaranActivity.EXTRA_NAMA_PRODUK,
            ArrayList(
                daftarKeranjang.map {
                    it.produk.namaProduk
                }
            )
        )

        // DATA HARGA PRODUK
        intent.putExtra(
            PembayaranActivity.EXTRA_HARGA_PRODUK,
            daftarKeranjang.map {
                it.produk.harga
            }.toDoubleArray()
        )

        // DATA JUMLAH PRODUK
        intent.putExtra(
            PembayaranActivity.EXTRA_JUMLAH_PRODUK,
            daftarKeranjang.map {
                it.jumlah
            }.toIntArray()
        )

        // TOTAL PEMBAYARAN
        intent.putExtra(
            PembayaranActivity.EXTRA_TOTAL,
            daftarKeranjang.sumOf {
                it.subtotal
            }
        )

        pembayaranLauncher.launch(intent)
    }
}
