
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProdukActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository
    private lateinit var adapter: ProdukAdapter
    private lateinit var rvProduk: RecyclerView
    private lateinit var etCariProduk: EditText
    private lateinit var tvEmptyState: TextView

    private lateinit var spinnerKategori: Spinner
    private lateinit var spinnerKadaluarsa: Spinner
    private lateinit var spinnerUrutkan: Spinner

    private lateinit var btnFilter: com.google.android.material.button.MaterialButton
    private lateinit var panelFilter: android.widget.LinearLayout

    private var semuaProduk = arrayListOf<Produk>()

    private lateinit var pilihanKadaluarsa: List<String>
    private lateinit var pilihanUrutan: List<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk)

        firebaseRepository = FirebaseRepository()

        pilihanKadaluarsa = listOf(
            getString(R.string.semua_tanggal),
            getString(R.string.belum_kadaluarsa),
            getString(R.string.sudah_kadaluarsa)
        )

        pilihanUrutan = listOf(
            getString(R.string.urutan_default),
            getString(R.string.harga_termurah),
            getString(R.string.harga_termahal),
            getString(R.string.stok_paling_sedikit),
            getString(R.string.stok_paling_banyak),
            getString(R.string.kadaluarsa_terdekat),
            getString(R.string.kadaluarsa_terjauh)
        )

        rvProduk = findViewById(R.id.rvProduk)
        etCariProduk = findViewById(R.id.etCariProduk)
        tvEmptyState = findViewById(R.id.tvEmptyState)

        spinnerKategori = findViewById(R.id.spinnerKategori)
        spinnerKadaluarsa = findViewById(R.id.spinnerKadaluarsa)
        spinnerUrutkan = findViewById(R.id.spinnerUrutkan)

        btnFilter = findViewById(R.id.btnFilter)
        panelFilter = findViewById(R.id.panelFilter)

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.setItemActiveIndicatorColor(
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#FCE8E8")
            )
        )

        bottomNavigation.selectedItemId = R.id.menu_inventaris

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.menu_beranda -> {
                    startActivity(
                        Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                        }
                    )
                    true
                }

                R.id.menu_inventaris -> true

                R.id.menu_kasir -> {
                    startActivity(Intent(this, KasirActivity::class.java))
                    true
                }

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

        // TOMBOL FILTER
        btnFilter.setOnClickListener {
            if (panelFilter.visibility == View.GONE) {
                panelFilter.visibility = View.VISIBLE
                btnFilter.text = getString(R.string.tutup_filter)
            } else {
                panelFilter.visibility = View.GONE
                btnFilter.text = getString(R.string.filter)
            }
        }

        // RECYCLER VIEW
        rvProduk.layoutManager = LinearLayoutManager(this)
        rvProduk.isNestedScrollingEnabled = false
        rvProduk.setHasFixedSize(false)

        adapter = ProdukAdapter(
            ArrayList(),
            { produk ->
                val intent = Intent(this, DetailProdukActivity::class.java)
                intent.putExtra("id_produk", produk.id)
                startActivity(intent)
            },
            { produk ->
                tampilkanDialogHapus(produk)
            }
        )

        rvProduk.adapter = adapter

        // TOMBOL TAMBAH PRODUK
        findViewById<Button>(R.id.btnTambahProduk).setOnClickListener {
            startActivity(
                Intent(this, TambahProdukActivity::class.java)
            )
        }

        // TOMBOL TRANSAKSI STOK
        findViewById<Button>(R.id.btnTransaksiStok).setOnClickListener {
            startActivity(
                Intent(this, TransaksiStokActivity::class.java)
            )
        }

        // TOMBOL RIWAYAT STOK
        findViewById<Button>(R.id.btnRiwayatStok).setOnClickListener {
            startActivity(
                Intent(this, RiwayatStokActivity::class.java)
            )
        }

        siapkanFilter()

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
                filterProduk()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // MEMUAT PRODUK DARI FIRESTORE
    private fun muatProduk() {
        firebaseRepository.getProduk(
            onSuccess = { daftarProduk ->
                semuaProduk = ArrayList(daftarProduk)

                if (::adapter.isInitialized) {
                    adapter.updateData(ArrayList(semuaProduk))
                    perbaruiKategori()
                    filterProduk()
                }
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

    // MENYIAPKAN PILIHAN FILTER
    private fun siapkanFilter() {

        val daftarKategori = listOf(
            getString(R.string.semua_kategori)
        )

        val adapterKategori = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )

        adapterKategori.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerKategori.adapter = adapterKategori

        val adapterKadaluarsa = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            pilihanKadaluarsa
        )

        adapterKadaluarsa.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerKadaluarsa.adapter = adapterKadaluarsa

        val adapterUrutan = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            pilihanUrutan
        )

        adapterUrutan.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerUrutkan.adapter = adapterUrutan

        val listener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                filterProduk()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerKategori.onItemSelectedListener = listener
        spinnerKadaluarsa.onItemSelectedListener = listener
        spinnerUrutkan.onItemSelectedListener = listener
    }

    // MEMBACA FORMAT TANGGAL
    private fun parseTanggal(tanggal: String): Date? {
        return try {
            val format = SimpleDateFormat(
                "dd-MM-yyyy",
                Locale.getDefault()
            )

            format.isLenient = false
            format.parse(tanggal)

        } catch (e: Exception) {
            null
        }
    }

    // PENCARIAN, FILTER, DAN PENGURUTAN PRODUK
    private fun filterProduk() {

        if (!::adapter.isInitialized) return

        val keyword = etCariProduk.text.toString().trim()

        val kategori = spinnerKategori.selectedItem?.toString()
            ?: getString(R.string.semua_kategori)

        val statusTanggal = spinnerKadaluarsa.selectedItem?.toString()
            ?: getString(R.string.semua_tanggal)

        val urutan = spinnerUrutkan.selectedItem?.toString()
            ?: getString(R.string.urutan_default)

        val formatTanggal = SimpleDateFormat(
            "dd-MM-yyyy",
            Locale.getDefault()
        )

        val hariIni = formatTanggal.parse(
            formatTanggal.format(Date())
        ) ?: Date()

        // FILTER PRODUK
        var hasilFilter = semuaProduk.filter { produk ->

            val cocokNama = produk.namaProduk.contains(
                keyword,
                ignoreCase = true
            )

            val cocokKategori =
                kategori == getString(R.string.semua_kategori) ||
                        produk.kategori == kategori

            val tanggalProduk = parseTanggal(
                produk.tanggalKadaluarsa
            )

            val cocokTanggal = when (statusTanggal) {

                getString(R.string.belum_kadaluarsa) ->
                    tanggalProduk != null &&
                            !tanggalProduk.before(hariIni)

                getString(R.string.sudah_kadaluarsa) ->
                    tanggalProduk != null &&
                            tanggalProduk.before(hariIni)

                else -> true
            }

            cocokNama && cocokKategori && cocokTanggal
        }

        // PENGURUTAN PRODUK
        hasilFilter = when (urutan) {

            getString(R.string.harga_termurah) ->
                hasilFilter.sortedBy { it.harga }

            getString(R.string.harga_termahal) ->
                hasilFilter.sortedByDescending { it.harga }

            getString(R.string.stok_paling_sedikit) ->
                hasilFilter.sortedBy { it.stok }

            getString(R.string.stok_paling_banyak) ->
                hasilFilter.sortedByDescending { it.stok }

            getString(R.string.kadaluarsa_terdekat) ->
                hasilFilter.sortedBy {
                    parseTanggal(it.tanggalKadaluarsa)
                        ?: Date(Long.MAX_VALUE)
                }

            getString(R.string.kadaluarsa_terjauh) ->
                hasilFilter.sortedByDescending {
                    parseTanggal(it.tanggalKadaluarsa)
                        ?: Date(Long.MIN_VALUE)
                }

            else -> hasilFilter
        }

        adapter.updateData(ArrayList(hasilFilter))

        // PESAN KETIKA PRODUK KOSONG
        if (hasilFilter.isEmpty()) {

            rvProduk.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE

            tvEmptyState.text = if (semuaProduk.isEmpty()) {
                getString(R.string.belum_ada_produk)
            } else {
                getString(R.string.produk_tidak_ditemukan)
            }

        } else {

            rvProduk.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
        }
    }

    // DIALOG HAPUS PRODUK
    private fun tampilkanDialogHapus(produk: Produk) {

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.judul_hapus_produk)
            .setMessage(
                getString(
                    R.string.konfirmasi_hapus_produk,
                    produk.namaProduk
                )
            )
            .setPositiveButton(R.string.hapus) { _, _ ->

                firebaseRepository.hapusProduk(
                    produk.id,
                    onSuccess = {

                        semuaProduk.removeAll { it.id == produk.id }

                        perbaruiKategori()
                        filterProduk()

                        Toast.makeText(
                            this,
                            getString(R.string.produk_berhasil_dihapus),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onFailure = { error ->

                        Toast.makeText(
                            this,
                            "Gagal menghapus produk: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                )
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    // MEMPERBARUI DAFTAR KATEGORI
    private fun perbaruiKategori() {

        val posisiLama = spinnerKategori.selectedItemPosition

        val daftarKategori = listOf(
            getString(R.string.semua_kategori)
        ) + semuaProduk.map { it.kategori }
            .distinct()
            .sorted()

        val adapterKategori = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori
        )

        adapterKategori.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerKategori.adapter = adapterKategori

        if (posisiLama < daftarKategori.size && posisiLama >= 0) {
            spinnerKategori.setSelection(posisiLama)
        }
    }

    // MEMUAT ULANG DATA KETIKA HALAMAN DIBUKA KEMBALI
    override fun onResume() {
        super.onResume()

        if (::firebaseRepository.isInitialized && ::adapter.isInitialized) {
            muatProduk()
        }
    }
}
