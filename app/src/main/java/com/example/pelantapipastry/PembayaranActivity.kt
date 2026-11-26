
package com.example.pelantapipastry

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository

    private lateinit var tvRingkasan: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvKembalian: TextView
    private lateinit var etUangDiterima: EditText
    private lateinit var btnProses: MaterialButton

    private lateinit var daftarDetail: ArrayList<DetailPenjualan>

    private var totalPembayaran = 0.0

    private val formatRupiah = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    companion object {
        const val EXTRA_PRODUK_ID = "extra_produk_id"
        const val EXTRA_NAMA_PRODUK = "extra_nama_produk"
        const val EXTRA_HARGA_PRODUK = "extra_harga_produk"
        const val EXTRA_JUMLAH_PRODUK = "extra_jumlah_produk"
        const val EXTRA_TOTAL = "extra_total"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pembayaran)

        firebaseRepository = FirebaseRepository()

        tvRingkasan = findViewById(R.id.tvRingkasanPembelian)
        tvTotal = findViewById(R.id.tvTotalPembayaran)
        tvKembalian = findViewById(R.id.tvKembalian)
        etUangDiterima = findViewById(R.id.etUangDiterima)
        btnProses = findViewById(R.id.btnProsesPembayaran)

        findViewById<ImageButton>(R.id.btnBackPembayaran)
            .setOnClickListener {
                finish()
            }

        if (!ambilDataKeranjang()) {
            Toast.makeText(
                this,
                getString(R.string.pembayaran_error_data),
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        tampilkanRingkasan()

        etUangDiterima.addTextChangedListener(
            object : TextWatcher {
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
                    etUangDiterima.error = null
                    hitungKembalian()
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )

        btnProses.setOnClickListener {
            prosesPembayaran()
        }
    }

    // MENGAMBIL DATA DARI KERANJANG
    private fun ambilDataKeranjang(): Boolean {

        val ids = intent.getIntArrayExtra(EXTRA_PRODUK_ID)
        val nama = intent.getStringArrayListExtra(EXTRA_NAMA_PRODUK)
        val harga = intent.getDoubleArrayExtra(EXTRA_HARGA_PRODUK)
        val jumlah = intent.getIntArrayExtra(EXTRA_JUMLAH_PRODUK)

        val totalDariKeranjang =
            intent.getDoubleExtra(EXTRA_TOTAL, -1.0)

        if (
            ids == null ||
            nama == null ||
            harga == null ||
            jumlah == null
        ) {
            return false
        }

        if (
            ids.isEmpty() ||
            ids.size != nama.size ||
            ids.size != harga.size ||
            ids.size != jumlah.size
        ) {
            return false
        }

        daftarDetail = ArrayList()

        for (i in ids.indices) {

            if (
                ids[i] <= 0 ||
                nama[i].isBlank() ||
                harga[i] <= 0 ||
                jumlah[i] <= 0
            ) {
                return false
            }

            daftarDetail.add(
                DetailPenjualan(
                    penjualanId = 0,
                    produkId = ids[i],
                    namaProduk = nama[i],
                    hargaSatuan = harga[i],
                    jumlah = jumlah[i],
                    subtotal = harga[i] * jumlah[i]
                )
            )
        }

        totalPembayaran = daftarDetail.sumOf {
            it.subtotal
        }

        if (
            totalDariKeranjang <= 0 ||
            kotlin.math.abs(totalPembayaran - totalDariKeranjang) > 0.01
        ) {
            return false
        }

        return true
    }

    // MENAMPILKAN RINGKASAN PEMBELIAN
    private fun tampilkanRingkasan() {

        val ringkasan = daftarDetail.joinToString("\n") { item ->
            getString(
                R.string.pembayaran_item_ringkasan,
                item.namaProduk,
                item.jumlah,
                formatRupiah.format(item.subtotal)
            )
        }

        tvRingkasan.text = ringkasan
        tvTotal.text = formatRupiah.format(totalPembayaran)
        tvKembalian.text = formatRupiah.format(0.0)
    }

    // MENGHITUNG KEMBALIAN
    private fun hitungKembalian() {

        val uang = etUangDiterima.text
            .toString()
            .trim()
            .toDoubleOrNull() ?: 0.0

        val kembalian = if (uang >= totalPembayaran) {
            uang - totalPembayaran
        } else {
            0.0
        }

        tvKembalian.text = formatRupiah.format(kembalian)
    }

    // MEMPROSES PEMBAYARAN
    private fun prosesPembayaran() {

        val uangText = etUangDiterima.text
            .toString()
            .trim()

        if (uangText.isEmpty()) {
            etUangDiterima.error =
                getString(R.string.pembayaran_error_uang_kosong)
            return
        }

        val uangDiterima = uangText.toDoubleOrNull()

        if (uangDiterima == null || uangDiterima <= 0) {
            etUangDiterima.error =
                getString(R.string.pembayaran_error_uang_kosong)
            return
        }

        if (uangDiterima < totalPembayaran) {
            etUangDiterima.error =
                getString(R.string.pembayaran_error_uang_kurang)
            return
        }

        val kembalian = uangDiterima - totalPembayaran

        val nomorTransaksi =
            "PTP-${System.currentTimeMillis()}"

        val tanggalTransaksi = SimpleDateFormat(
            "dd-MM-yyyy HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val penjualan = Penjualan(
            nomorTransaksi = nomorTransaksi,
            tanggalTransaksi = tanggalTransaksi,
            totalPembayaran = totalPembayaran,
            uangDiterima = uangDiterima,
            kembalian = kembalian
        )

        btnProses.isEnabled = false

        // SIMPAN TRANSAKSI KE FIRESTORE
        firebaseRepository.simpanPenjualan(
            penjualan = penjualan,
            daftarDetail = daftarDetail,
            onSuccess = {

                // SIMPAN NOTIFIKASI PENJUALAN KE ROOM DB & SYSTEM NOTIFICATION
                NotificationHelper.saveAndShowNotification(
                    context = this,
                    title = "Penjualan Berhasil 🛒",
                    message = "Penjualan baru ${formatRupiah.format(totalPembayaran)} berhasil dicatat (No: $nomorTransaksi).",
                    type = "SALES"
                )

                // PERIKSA STOK TERBARU UNTUK NOTIFIKASI
                daftarDetail.forEach { item ->

                    firebaseRepository.getProdukById(
                        id = item.produkId,
                        onSuccess = { produkTerbaru ->

                            if (
                                produkTerbaru != null &&
                                produkTerbaru.stok <= 5
                            ) {
                                NotificationHelper.saveAndShowNotification(
                                    context = this,
                                    title = getString(R.string.notification_stock_title),
                                    message = getString(R.string.notification_stock_short, produkTerbaru.namaProduk, produkTerbaru.stok),
                                    type = "STOCK",
                                    notificationId = produkTerbaru.id
                                )
                            }
                        },
                        onFailure = {
                            // Notifikasi tidak mengubah status transaksi.
                        }
                    )
                }

                // TAMPILKAN KONFIRMASI
                val pesan = getString(
                    R.string.pembayaran_detail_sukses,
                    nomorTransaksi,
                    formatRupiah.format(totalPembayaran),
                    formatRupiah.format(kembalian)
                )

                AlertDialog.Builder(this)
                    .setTitle(R.string.pembayaran_berhasil)
                    .setMessage(pesan)
                    .setPositiveButton(android.R.string.ok) { _, _ ->
                        setResult(RESULT_OK)
                        finish()
                    }
                    .setCancelable(false)
                    .show()
            },
            onFailure = { error ->

                btnProses.isEnabled = true

                Toast.makeText(
                    this,
                    error.message
                        ?: getString(R.string.pembayaran_gagal),
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}
