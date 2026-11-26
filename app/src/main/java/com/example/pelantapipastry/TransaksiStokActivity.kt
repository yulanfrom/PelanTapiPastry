package com.example.pelantapipastry

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransaksiStokActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository
    private lateinit var spinnerProduk: Spinner
    private lateinit var spinnerJenis: Spinner
    private lateinit var etJumlah: EditText
    private lateinit var etTanggal: EditText
    private lateinit var btnSimpan: MaterialButton

    private var daftarProduk: List<Produk> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaksi_stok)

        firebaseRepository = FirebaseRepository()

        // TOMBOL KEMBALI
        findViewById<ImageButton>(R.id.btnBackTransaksi)
            .setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

        // INISIALISASI KOMPONEN
        spinnerProduk = findViewById(R.id.spinnerProduk)
        spinnerJenis = findViewById(R.id.spinnerJenisTransaksi)
        etJumlah = findViewById(R.id.etJumlahStok)
        etTanggal = findViewById(R.id.etTanggalTransaksi)
        btnSimpan = findViewById(R.id.btnSimpanTransaksi)

        val btnBatal =
            findViewById<MaterialButton>(R.id.btnBatalTransaksi)

        // PERSIAPAN FORM
        aturSpinnerJenis()
        aturTanggal()
        aturSpinnerProduk()

        // TOMBOL SIMPAN
        btnSimpan.setOnClickListener {
            simpanTransaksi()
        }

        // TOMBOL BATAL
        btnBatal.setOnClickListener {
            finish()
        }
    }

    // HELPER ADAPTER SPINNER DENGAN WARNA TEXT COFFEE DAN 14SP
    private fun createCustomSpinnerAdapter(items: List<String>): ArrayAdapter<String> {
        return object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                (view as? TextView)?.setTextColor(resources.getColor(R.color.coffee, theme))
                (view as? TextView)?.textSize = 14f
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                (view as? TextView)?.setTextColor(resources.getColor(R.color.coffee, theme))
                (view as? TextView)?.textSize = 14f
                return view
            }
        }
    }

    // MEMUAT PRODUK DARI FIRESTORE
    private fun aturSpinnerProduk() {
        btnSimpan.isEnabled = false

        firebaseRepository.getProduk(
            onSuccess = { daftar ->
                daftarProduk = daftar

                if (daftarProduk.isEmpty()) {
                    Toast.makeText(
                        this,
                        getString(R.string.pesan_belum_ada_produk_transaksi),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                    return@getProduk
                }

                val adapter = createCustomSpinnerAdapter(daftarProduk.map { it.namaProduk })
                adapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
                )

                spinnerProduk.adapter = adapter
                btnSimpan.isEnabled = true
            },
            onFailure = { error ->
                Toast.makeText(
                    this,
                    error.message ?: "Gagal memuat produk",
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            }
        )
    }

    // MENYIAPKAN JENIS TRANSAKSI
    private fun aturSpinnerJenis() {
        val jenisTransaksi = listOf(
            getString(R.string.stok_masuk),
            getString(R.string.stok_keluar)
        )

        val adapter = createCustomSpinnerAdapter(jenisTransaksi)
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerJenis.adapter = adapter
    }

    // MENYIAPKAN TANGGAL TRANSAKSI
    private fun aturTanggal() {
        val formatTanggal = SimpleDateFormat(
            "dd-MM-yyyy",
            Locale.getDefault()
        )

        etTanggal.setText(
            formatTanggal.format(Calendar.getInstance().time)
        )

        etTanggal.setOnClickListener {
            val kalender = Calendar.getInstance()

            val datePicker = DatePickerDialog(
                this,
                { _, tahun, bulan, hari ->
                    val tanggal = String.format(
                        Locale.getDefault(),
                        "%02d-%02d-%04d",
                        hari,
                        bulan + 1,
                        tahun
                    )

                    etTanggal.setText(tanggal)
                },
                kalender.get(Calendar.YEAR),
                kalender.get(Calendar.MONTH),
                kalender.get(Calendar.DAY_OF_MONTH)
            )

            datePicker.datePicker.maxDate =
                System.currentTimeMillis()

            datePicker.show()
        }
    }

    // MENYIMPAN TRANSAKSI STOK KE FIRESTORE
    private fun simpanTransaksi() {
        if (daftarProduk.isEmpty()) return

        val jumlahText = etJumlah.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()

        // VALIDASI JUMLAH KOSONG
        if (jumlahText.isEmpty()) {
            etJumlah.error =
                getString(R.string.error_jumlah_stok_wajib)
            return
        }

        // VALIDASI JUMLAH HARUS POSITIF
        val jumlah = jumlahText.toIntOrNull()

        if (jumlah == null || jumlah <= 0) {
            etJumlah.error =
                getString(R.string.error_jumlah_harus_positif)
            return
        }

        // VALIDASI TANGGAL
        if (tanggal.isEmpty()) {
            etTanggal.error =
                getString(R.string.error_tanggal_wajib)
            return
        }

        val posisi = spinnerProduk.selectedItemPosition

        if (posisi !in daftarProduk.indices) return

        val produk = daftarProduk[posisi]
        val jenis = spinnerJenis.selectedItem.toString()
        val stokMasuk = getString(R.string.stok_masuk)
        val stokKeluar = getString(R.string.stok_keluar)

        // VALIDASI STOK KELUAR
        if (jenis == stokKeluar && jumlah > produk.stok) {
            etJumlah.error = getString(
                R.string.error_stok_tersedia,
                produk.stok
            )

            Toast.makeText(
                this,
                getString(R.string.pesan_stok_tidak_mencukupi),
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // CEGAH KLIK BERULANG
        btnSimpan.isEnabled = false

        firebaseRepository.transaksiStok(
            produkId = produk.id,
            jenisTransaksi = jenis,
            jumlah = jumlah,
            tanggal = tanggal,
            onSuccess = { stokTerkini ->

                val pesan = if (jenis == stokMasuk) {
                    getString(R.string.pesan_stok_berhasil_masuk)
                } else {
                    getString(R.string.pesan_stok_berhasil_keluar)
                }

                // NOTIFIKASI JIKA STOK 5 PCS ATAU KURANG
                if (stokTerkini <= 5) {
                    NotificationHelper.tampilkanNotifikasiStok(
                        context = this,
                        namaProduk = produk.namaProduk,
                        stok = stokTerkini,
                        notificationId = produk.id
                    )
                }

                Toast.makeText(
                    this,
                    pesan,
                    Toast.LENGTH_SHORT
                ).show()

                setResult(RESULT_OK)
                finish()
            },
            onFailure = { error ->
                btnSimpan.isEnabled = true

                Toast.makeText(
                    this,
                    error.message ?: getString(R.string.pesan_transaksi_gagal),
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}
