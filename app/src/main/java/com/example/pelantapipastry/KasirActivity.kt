package com.example.pelantapipastry

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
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
    private lateinit var llKeranjangContainer: LinearLayout

    private lateinit var etCariProduk: EditText

    private lateinit var tvProdukKosong: TextView
    private lateinit var tvKeranjangKosong: TextView
    private lateinit var tvJumlahItem: TextView
    private lateinit var tvTotalBelanja: TextView

    private lateinit var btnLanjutPembayaran: MaterialButton

    private lateinit var adapterProduk: ProdukKasirAdapter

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
        llKeranjangContainer = findViewById(R.id.llKeranjangContainer)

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
            ColorStateList.valueOf(
                Color.parseColor("#FCE8E8")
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

        // LAYOUT MANAGER PRODUK
        rvProduk.layoutManager = LinearLayoutManager(this)

        // ADAPTER PRODUK
        adapterProduk = ProdukKasirAdapter(
            ArrayList()
        ) { produk ->
            tambahKeKeranjang(produk)
        }

        rvProduk.adapter = adapterProduk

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

            rvProduk.visibility = View.GONE
            tvProdukKosong.visibility = View.VISIBLE
            tvProdukKosong.text = getString(R.string.belum_ada_produk)

        } else {

            rvProduk.visibility = View.VISIBLE
            tvProdukKosong.visibility = View.GONE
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

            rvProduk.visibility = View.GONE
            tvProdukKosong.visibility = View.VISIBLE

            tvProdukKosong.text = if (semuaProduk.isEmpty()) {
                getString(R.string.belum_ada_produk)
            } else {
                getString(R.string.kasir_produk_tidak_ditemukan)
            }

        } else {

            rvProduk.visibility = View.VISIBLE
            tvProdukKosong.visibility = View.GONE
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

        // Cek berdasarkan nama produk dan id agar produk berbeda tersimpan sebagai item terpisah
        val itemLama = daftarKeranjang.find {
            it.produk.namaProduk.equals(produk.namaProduk, ignoreCase = true) ||
                    (produk.id != 0 && it.produk.id == produk.id)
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

    // MEMPERBARUI JUMLAH ITEM, TOTAL BELANJA, DAN MERENDER KARTU KERANJANG SECARA DINAMIS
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

        // RENDER KARTU KERANJANG SECARA DINAMIS KE LL_KERANJANG_CONTAINER
        llKeranjangContainer.removeAllViews()

        if (daftarKeranjang.isEmpty()) {

            llKeranjangContainer.visibility = View.GONE
            tvKeranjangKosong.visibility = View.VISIBLE

        } else {

            llKeranjangContainer.visibility = View.VISIBLE
            tvKeranjangKosong.visibility = View.GONE

            daftarKeranjang.forEach { item ->
                val itemView = LayoutInflater.from(this).inflate(R.layout.item_keranjang, llKeranjangContainer, false)

                val tvNama = itemView.findViewById<TextView>(R.id.tvNamaProdukKeranjang)
                val tvHarga = itemView.findViewById<TextView>(R.id.tvHargaProdukKeranjang)
                val tvJumlah = itemView.findViewById<TextView>(R.id.tvJumlahProdukKeranjang)
                val tvSubtotal = itemView.findViewById<TextView>(R.id.tvSubtotalProdukKeranjang)
                val btnTambah = itemView.findViewById<MaterialButton>(R.id.btnTambahJumlah)
                val btnKurangi = itemView.findViewById<MaterialButton>(R.id.btnKurangiJumlah)
                val btnHapus = itemView.findViewById<ImageButton>(R.id.btnHapusItem)

                tvNama.text = item.produk.namaProduk
                tvHarga.text = getString(R.string.format_harga_produk, formatRupiah.format(item.produk.harga))
                tvJumlah.text = item.jumlah.toString()
                tvSubtotal.text = getString(R.string.format_subtotal_keranjang, formatRupiah.format(item.subtotal))

                btnKurangi.isEnabled = item.jumlah > 1
                btnKurangi.setOnClickListener {
                    if (item.jumlah > 1) {
                        item.jumlah--
                        perbaruiTampilanKeranjang()
                    }
                }

                btnTambah.isEnabled = item.jumlah < item.produk.stok
                btnTambah.setOnClickListener {
                    if (item.jumlah < item.produk.stok) {
                        item.jumlah++
                        perbaruiTampilanKeranjang()
                    }
                }

                btnHapus.setOnClickListener {
                    daftarKeranjang.remove(item)
                    perbaruiTampilanKeranjang()
                }

                llKeranjangContainer.addView(itemView)
            }
        }

        // TOMBOL AKTIF JIKA KERANJANG TIDAK KOSONG
        btnLanjutPembayaran.isEnabled = daftarKeranjang.isNotEmpty()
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
