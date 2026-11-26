
package com.example.pelantapipastry

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale

class TambahProdukActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository

    private var idProduk: Int = -1
    private var modeEdit: Boolean = false

    private lateinit var etNamaProduk: EditText
    private lateinit var etKategori: EditText
    private lateinit var etHarga: EditText
    private lateinit var etStok: EditText
    private lateinit var etTanggalKadaluarsa: EditText

    private lateinit var ivFotoProduk: ImageView
    private lateinit var tvPlaceholderFoto: View
    private lateinit var btnSimpanProduk: Button

    private lateinit var pilihFotoLauncher: ActivityResultLauncher<String>
    private lateinit var ambilFotoLauncher: ActivityResultLauncher<Uri>

    private var fotoProdukPath: String? = null
    private var fotoKameraFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        pilihFotoLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                salinFotoGaleri(uri)
            }
        }

        ambilFotoLauncher = registerForActivityResult(
            ActivityResultContracts.TakePicture()
        ) { berhasil ->
            if (berhasil) {
                fotoKameraFile?.let {
                    tampilkanFoto(it.absolutePath)
                }
            } else {
                Toast.makeText(
                    this,
                    "Pengambilan foto dibatalkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        setContentView(R.layout.activity_tambah_produk)

        firebaseRepository = FirebaseRepository()

        findViewById<ImageButton>(R.id.btnBackTambah)
            .setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

        etNamaProduk = findViewById(R.id.etNamaProduk)
        etKategori = findViewById(R.id.etKategori)
        etHarga = findViewById(R.id.etHarga)
        etStok = findViewById(R.id.etStok)
        etTanggalKadaluarsa = findViewById(R.id.etTanggalKadaluarsa)

        ivFotoProduk = findViewById(R.id.ivFotoProduk)
        tvPlaceholderFoto = findViewById(R.id.tvPlaceholderFoto)

        val btnAmbilFoto = findViewById<Button>(R.id.btnAmbilFoto)
        val btnPilihGaleri = findViewById<Button>(R.id.btnPilihGaleri)

        btnSimpanProduk = findViewById(R.id.btnSimpanProduk)
        val btnBatal = findViewById<Button>(R.id.btnBatal)

        btnAmbilFoto.setOnClickListener {
            bukaKamera()
        }

        btnPilihGaleri.setOnClickListener {
            pilihFotoLauncher.launch("image/*")
        }

        idProduk = intent.getIntExtra("id_produk", -1)
        modeEdit = idProduk != -1

        if (modeEdit) {
            title = getString(R.string.judul_edit_produk)
            btnSimpanProduk.text = getString(R.string.simpan_perubahan)
            isiFormEdit()
        } else {
            title = getString(R.string.tambah_produk)
            btnSimpanProduk.text = getString(R.string.simpan_produk)
        }

        etTanggalKadaluarsa.setOnClickListener {
            tampilkanDatePicker()
        }

        btnSimpanProduk.setOnClickListener {
            simpanProduk()
        }

        btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun bukaKamera() {
        try {
            val folderFoto = getExternalFilesDir(
                Environment.DIRECTORY_PICTURES
            ) ?: filesDir

            if (!folderFoto.exists()) {
                folderFoto.mkdirs()
            }

            val fileFoto = File.createTempFile(
                "foto_produk_",
                ".jpg",
                folderFoto
            )

            fotoKameraFile = fileFoto

            val uriFoto = FileProvider.getUriForFile(
                this,
                "com.example.pelantapipastry.fileprovider",
                fileFoto
            )

            ambilFotoLauncher.launch(uriFoto)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Kamera tidak dapat dibuka: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun salinFotoGaleri(uri: Uri) {
        try {
            val folderFoto = getExternalFilesDir(
                Environment.DIRECTORY_PICTURES
            ) ?: filesDir

            if (!folderFoto.exists()) {
                folderFoto.mkdirs()
            }

            val fileFoto = File.createTempFile(
                "galeri_produk_",
                ".jpg",
                folderFoto
            )

            val inputStream = contentResolver.openInputStream(uri)
                ?: throw Exception("Foto tidak dapat dibuka")

            inputStream.use { input ->
                FileOutputStream(fileFoto).use { output ->
                    input.copyTo(output)
                }
            }

            tampilkanFoto(fileFoto.absolutePath)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Gagal memilih foto: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun tampilkanFoto(path: String) {
        val fileFoto = File(path)

        if (fileFoto.exists()) {
            fotoProdukPath = fileFoto.absolutePath

            ivFotoProduk.setImageURI(null)
            ivFotoProduk.setImageURI(Uri.fromFile(fileFoto))

            ivFotoProduk.visibility = View.VISIBLE
            tvPlaceholderFoto.visibility = View.GONE
        }
    }

    private fun tampilkanFotoOnline(url: String) {
        Glide.with(this)
            .load(url)
            .into(ivFotoProduk)

        ivFotoProduk.visibility = View.VISIBLE
        tvPlaceholderFoto.visibility = View.GONE
    }

    private fun isiFormEdit() {
        firebaseRepository.getProdukById(
            id = idProduk,
            onSuccess = { produk ->
                if (produk != null) {

                    etNamaProduk.setText(produk.namaProduk)
                    etKategori.setText(produk.kategori)
                    etHarga.setText(produk.harga.toString())
                    etStok.setText(produk.stok.toString())
                    etTanggalKadaluarsa.setText(
                        produk.tanggalKadaluarsa
                    )

                    fotoProdukPath = produk.fotoPath

                    if (!fotoProdukPath.isNullOrEmpty()) {
                        when {
                            fotoProdukPath!!.startsWith("data:image/") -> {
                                val fotoBase64 = fotoProdukPath!!.substringAfter(",")

                                try {
                                    val bytes = android.util.Base64.decode(
                                        fotoBase64,
                                        android.util.Base64.DEFAULT
                                    )

                                    Glide.with(this)
                                        .load(bytes)
                                        .into(ivFotoProduk)

                                    ivFotoProduk.visibility = View.VISIBLE
                                    tvPlaceholderFoto.visibility = View.GONE

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        this,
                                        "Gagal menampilkan foto produk",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            fotoProdukPath!!.startsWith("https://") -> {
                                tampilkanFotoOnline(fotoProdukPath!!)
                            }

                            else -> {
                                val fileFoto = File(fotoProdukPath!!)
                                if (fileFoto.exists()) {
                                    tampilkanFoto(fileFoto.absolutePath)
                                }
                            }
                        }
                    }

                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.pesan_data_produk_tidak_ditemukan),
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
            },
            onFailure = { error ->
                Toast.makeText(
                    this,
                    "Gagal mengambil produk: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    private fun tampilkanDatePicker() {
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

                etTanggalKadaluarsa.setText(tanggal)
            },
            kalender.get(Calendar.YEAR),
            kalender.get(Calendar.MONTH),
            kalender.get(Calendar.DAY_OF_MONTH)
        )

        datePicker.datePicker.minDate = System.currentTimeMillis()
        datePicker.show()
    }

    private fun simpanProduk() {

        val nama = etNamaProduk.text.toString().trim()
        val kategori = etKategori.text.toString().trim()
        val hargaText = etHarga.text.toString().trim()
        val stokText = etStok.text.toString().trim()
        val tanggal = etTanggalKadaluarsa.text.toString().trim()

        if (
            nama.isEmpty() ||
            kategori.isEmpty() ||
            hargaText.isEmpty() ||
            stokText.isEmpty() ||
            tanggal.isEmpty()
        ) {
            Toast.makeText(
                this,
                getString(R.string.semua_data_produk_wajib_diisi),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val harga = hargaText.toDoubleOrNull()
        val stok = stokText.toIntOrNull()

        if (harga == null || harga <= 0) {
            etHarga.error = getString(R.string.error_harga_lebih_dari_nol)
            return
        }

        if (stok == null || stok < 0) {
            etStok.error = getString(R.string.error_stok_tidak_negatif)
            return
        }

        val fotoLokal = fotoProdukPath?.let { File(it) }

        btnSimpanProduk.isEnabled = false

        if (fotoLokal != null && fotoLokal.exists()) {

            firebaseRepository.uploadFotoProduk(
                file = fotoLokal,
                onSuccess = { urlFoto ->
                    simpanDataProduk(
                        nama,
                        kategori,
                        harga,
                        stok,
                        tanggal,
                        urlFoto
                    )
                },
                onFailure = { error ->
                    btnSimpanProduk.isEnabled = true

                    Toast.makeText(
                        this,
                        "Gagal mengunggah foto: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )

        } else {
            // Jika edit tanpa mengganti foto,
            // URL foto sebelumnya tetap digunakan.
            simpanDataProduk(
                nama,
                kategori,
                harga,
                stok,
                tanggal,
                fotoProdukPath
            )
        }
    }

    private fun simpanDataProduk(
        nama: String,
        kategori: String,
        harga: Double,
        stok: Int,
        tanggal: String,
        fotoUrl: String?
    ) {

        val produk = Produk(
            id = if (modeEdit) idProduk else 0,
            namaProduk = nama,
            kategori = kategori,
            harga = harga,
            stok = stok,
            tanggalKadaluarsa = tanggal,
            fotoPath = fotoUrl
        )

        firebaseRepository.simpanProduk(
            produk = produk,
            onSuccess = {
                val pesan = if (modeEdit) {
                    getString(R.string.produk_berhasil_diperbarui)
                } else {
                    getString(R.string.produk_berhasil_disimpan)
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
                btnSimpanProduk.isEnabled = true

                Toast.makeText(
                    this,
                    "Gagal menyimpan produk: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }
}
