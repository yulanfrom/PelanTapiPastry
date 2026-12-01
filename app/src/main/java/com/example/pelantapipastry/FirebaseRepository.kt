package com.example.pelantapipastry

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale


class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Mengambil lokasi koleksi berdasarkan akun yang sedang login
    private fun userCollection(nama: String) =
        firestore.collection("users")
            .document(
                auth.currentUser?.uid
                    ?: throw IllegalStateException("Pengguna belum login")
            )
            .collection(nama)

    // Mengambil referensi counter ID
    private fun counterDocument(nama: String) =
        firestore.collection("users")
            .document(
                auth.currentUser?.uid
                    ?: throw IllegalStateException("Pengguna belum login")
            )
            .collection("_counters")
            .document(nama)

    // Mengambil semua produk
    fun getProduk(
        onSuccess: (List<Produk>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("produk")
            .get()
            .addOnSuccessListener { result ->

                val daftar = result.documents.mapNotNull { doc ->
                    doc.toObject(Produk::class.java)?.copy(
                        id = doc.getLong("id")?.toInt()
                            ?: doc.id.toIntOrNull()
                            ?: 0
                    )
                }

                onSuccess(daftar.sortedByDescending { it.id })
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    // Menyimpan produk baru atau memperbarui produk
    fun simpanProduk(
        produk: Produk,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        fun simpanDenganId(id: Int) {

            val data = hashMapOf(
                "id" to id,
                "namaProduk" to produk.namaProduk,
                "kategori" to produk.kategori,
                "harga" to produk.harga,
                "stok" to produk.stok,
                "tanggalKadaluarsa" to produk.tanggalKadaluarsa,
                "fotoPath" to produk.fotoPath
            )

            userCollection("produk")
                .document(id.toString())
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    onSuccess()
                }
                .addOnFailureListener {
                    onFailure(it)
                }
        }

        // Jika ID sudah ada, berarti memperbarui produk
        if (produk.id > 0) {
            simpanDenganId(produk.id)
            return
        }

        // Jika produk baru, buat ID otomatis melalui counter Firestore
        firestore.runTransaction { transaction ->

            val counterRef = counterDocument("produk")
            val snapshot = transaction.get(counterRef)

            val idBaru = (snapshot.getLong("lastId") ?: 0L) + 1L

            transaction.set(
                counterRef,
                mapOf("lastId" to idBaru)
            )

            idBaru.toInt()

        }.addOnSuccessListener { idBaru ->
            simpanDenganId(idBaru)
        }.addOnFailureListener {
            onFailure(it)
        }
    }

    // Mengambil produk berdasarkan ID
    fun getProdukById(
        id: Int,
        onSuccess: (Produk?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("produk")
            .document(id.toString())
            .get()
            .addOnSuccessListener { doc ->

                val produk = if (doc.exists()) {
                    doc.toObject(Produk::class.java)?.copy(
                        id = doc.getLong("id")?.toInt() ?: id
                    )
                } else {
                    null
                }

                onSuccess(produk)
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    // Menghapus produk berdasarkan ID
    fun hapusProduk(
        id: Int,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("produk")
            .document(id.toString())
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }

    // Mengambil semua transaksi penjualan
    fun getPenjualan(
        onSuccess: (List<Penjualan>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("penjualan")
            .get()
            .addOnSuccessListener { result ->

                val daftar = result.documents.mapIndexed { index, doc ->
                    val penjualan = doc.toObject(Penjualan::class.java)
                    val parsedId = doc.getLong("id")?.toInt()
                        ?: doc.id.toIntOrNull()
                        ?: (index + 1)

                    penjualan?.copy(id = parsedId) ?: Penjualan(
                        id = parsedId,
                        nomorTransaksi = doc.getString("nomorTransaksi") ?: "",
                        tanggalTransaksi = doc.getString("tanggalTransaksi") ?: "",
                        totalPembayaran = doc.getDouble("totalPembayaran") ?: 0.0,
                        uangDiterima = doc.getDouble("uangDiterima") ?: 0.0,
                        kembalian = doc.getDouble("kembalian") ?: 0.0
                    )
                }

                onSuccess(daftar.sortedByDescending { it.id })
            }
            .addOnFailureListener {
                onFailure(it)
            }
    }


    // MENYIMPAN PENJUALAN DAN MENGURANGI STOK SECARA ATOMIK
    fun simpanPenjualan(
        penjualan: Penjualan,
        daftarDetail: List<DetailPenjualan>,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        try {
            val produkCollection = userCollection("produk")
            val penjualanCollection = userCollection("penjualan")
            val detailCollection = userCollection("detail_penjualan")
            val riwayatCollection = userCollection("riwayat_stok")

            val counterPenjualan = counterDocument("penjualan")
            val counterDetail = counterDocument("detail_penjualan")
            val counterRiwayat = counterDocument("riwayat_stok")

            firestore.runTransaction { transaction ->

                // BACA COUNTER
                val penjualanCounter = transaction.get(counterPenjualan)
                val detailCounter = transaction.get(counterDetail)
                val riwayatCounter = transaction.get(counterRiwayat)

                var idPenjualan =
                    (penjualanCounter.getLong("lastId") ?: 0L) + 1L

                var idDetail =
                    detailCounter.getLong("lastId") ?: 0L

                var idRiwayat =
                    riwayatCounter.getLong("lastId") ?: 0L

                // BACA SEMUA PRODUK TERLEBIH DAHULU
                val produkRefs = daftarDetail.map { detail ->
                    produkCollection.document(detail.produkId.toString())
                }

                val produkSnapshots = produkRefs.map { ref ->
                    transaction.get(ref)
                }

                // VALIDASI STOK
                for (i in daftarDetail.indices) {
                    val detail = daftarDetail[i]
                    val snapshot = produkSnapshots[i]

                    if (!snapshot.exists()) {
                        throw IllegalStateException(
                            "Produk ${detail.namaProduk} tidak ditemukan."
                        )
                    }

                    val stokSekarang =
                        snapshot.getLong("stok")?.toInt() ?: 0

                    if (stokSekarang < detail.jumlah) {
                        throw IllegalStateException(
                            "Stok ${detail.namaProduk} tidak mencukupi. " +
                                    "Stok tersedia: $stokSekarang"
                        )
                    }
                }

                // SIMPAN DATA PENJUALAN
                val dataPenjualan = hashMapOf(
                    "id" to idPenjualan.toInt(),
                    "nomorTransaksi" to penjualan.nomorTransaksi,
                    "tanggalTransaksi" to penjualan.tanggalTransaksi,
                    "totalPembayaran" to penjualan.totalPembayaran,
                    "uangDiterima" to penjualan.uangDiterima,
                    "kembalian" to penjualan.kembalian
                )

                transaction.set(
                    penjualanCollection.document(idPenjualan.toString()),
                    dataPenjualan
                )

                // SIMPAN DETAIL DAN RIWAYAT, SEKALIGUS UPDATE STOK
                for (i in daftarDetail.indices) {

                    val detail = daftarDetail[i]
                    val produkSnapshot = produkSnapshots[i]
                    val stokLama =
                        produkSnapshot.getLong("stok")?.toInt() ?: 0

                    val stokBaru = stokLama - detail.jumlah

                    idDetail++

                    val dataDetail = hashMapOf(
                        "id" to idDetail.toInt(),
                        "penjualanId" to idPenjualan.toInt(),
                        "produkId" to detail.produkId,
                        "namaProduk" to detail.namaProduk,
                        "hargaSatuan" to detail.hargaSatuan,
                        "jumlah" to detail.jumlah,
                        "subtotal" to detail.subtotal
                    )

                    transaction.set(
                        detailCollection.document(idDetail.toString()),
                        dataDetail
                    )

                    // UPDATE STOK PRODUK
                    transaction.update(
                        produkRefs[i],
                        "stok",
                        stokBaru
                    )

                    // CATAT RIWAYAT STOK KELUAR
                    idRiwayat++

                    val dataRiwayat = hashMapOf(
                        "id_riwayat" to idRiwayat.toInt(),
                        "produk_id" to detail.produkId,
                        "nama_produk" to detail.namaProduk,
                        "jenis_transaksi" to "Keluar",
                        "jumlah" to detail.jumlah,
                        "tanggal" to penjualan.tanggalTransaksi
                    )

                    transaction.set(
                        riwayatCollection.document(idRiwayat.toString()),
                        dataRiwayat
                    )
                }

                // SIMPAN COUNTER TERBARU
                transaction.set(
                    counterPenjualan,
                    mapOf("lastId" to idPenjualan)
                )

                transaction.set(
                    counterDetail,
                    mapOf("lastId" to idDetail)
                )

                transaction.set(
                    counterRiwayat,
                    mapOf("lastId" to idRiwayat)
                )

                true

            }.addOnSuccessListener {
                onSuccess()
            }.addOnFailureListener { error ->
                onFailure(error)
            }

        } catch (e: Exception) {
            onFailure(e)
        }
    }


    // MENGAMBIL DETAIL PENJUALAN BERDASARKAN ID TRANSAKSI
    fun getDetailPenjualan(
        idPenjualan: Int,
        onSuccess: (List<DetailPenjualan>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("detail_penjualan")
            .whereEqualTo("penjualanId", idPenjualan)
            .get()
            .addOnSuccessListener { result ->

                val daftarDetail = result.documents.mapNotNull { doc ->
                    doc.toObject(DetailPenjualan::class.java)
                }

                onSuccess(daftarDetail)
            }
            .addOnFailureListener { error ->
                onFailure(error)
            }
    }


    // MENGAMBIL SEMUA RIWAYAT STOK DARI FIRESTORE
    fun getAllRiwayat(
        onSuccess: (List<RiwayatStok>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("riwayat_stok")
            .get()
            .addOnSuccessListener { result ->

                val daftarRiwayat = result.documents.mapNotNull { doc ->

                    val id = doc.getLong("id_riwayat")?.toInt() ?: 0
                    val produkId = doc.getLong("produk_id")?.toInt() ?: 0
                    val namaProduk = doc.getString("nama_produk") ?: ""
                    val jenisTransaksi = doc.getString("jenis_transaksi") ?: ""
                    val jumlah = doc.getLong("jumlah")?.toInt() ?: 0
                    val tanggal = doc.getString("tanggal") ?: ""

                    RiwayatStok(
                        id = id,
                        produkId = produkId,
                        namaProduk = namaProduk,
                        jenisTransaksi = jenisTransaksi,
                        jumlah = jumlah,
                        tanggal = tanggal
                    )
                }

                onSuccess(daftarRiwayat.sortedByDescending { it.id })
            }
            .addOnFailureListener { error ->
                onFailure(error)
            }
    }


    fun transaksiStok(
        produkId: Int,
        jenisTransaksi: String,
        jumlah: Int,
        tanggal: String,
        onSuccess: (Int) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val productRef = userCollection("produk").document(produkId.toString())
        val counterRef = counterDocument("riwayat_stok")

        firestore.runTransaction { transaction ->

            // BACA DATA PRODUK DAN COUNTER
            val productSnapshot = transaction.get(productRef)
            val counterSnapshot = transaction.get(counterRef)

            if (!productSnapshot.exists()) {
                throw IllegalStateException("Produk tidak ditemukan.")
            }

            val stokSekarang =
                productSnapshot.getLong("stok")?.toInt() ?: 0

            val namaProduk =
                productSnapshot.getString("namaProduk") ?: ""

            val jenis = jenisTransaksi.lowercase(Locale.ROOT)

            val stokBaru = when {
                jenis.contains("masuk") -> stokSekarang + jumlah

                jenis.contains("keluar") -> {
                    if (jumlah > stokSekarang) {
                        throw IllegalArgumentException(
                            "Stok tidak mencukupi. Stok tersedia: $stokSekarang"
                        )
                    }
                    stokSekarang - jumlah
                }

                else -> throw IllegalArgumentException(
                    "Jenis transaksi tidak valid."
                )
            }

            val idRiwayat =
                (counterSnapshot.getLong("lastId") ?: 0L) + 1L

            // PERBARUI STOK PRODUK
            transaction.update(productRef, "stok", stokBaru)

            // SIMPAN RIWAYAT STOK
            val dataRiwayat = hashMapOf(
                "id_riwayat" to idRiwayat,
                "produk_id" to produkId,
                "nama_produk" to namaProduk,
                "jenis_transaksi" to jenisTransaksi,
                "jumlah" to jumlah,
                "tanggal" to tanggal
            )

            transaction.set(
                userCollection("riwayat_stok").document(idRiwayat.toString()),
                dataRiwayat
            )

            // PERBARUI COUNTER
            transaction.set(
                counterRef,
                mapOf("lastId" to idRiwayat)
            )

            stokBaru
        }.addOnSuccessListener { stokBaru ->
            onSuccess(stokBaru)
        }.addOnFailureListener { error ->
            onFailure(error)
        }
    }


    fun getProdukTerlaris(
        onSuccess: (Pair<String, Int>?) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        userCollection("detail_penjualan")
            .get()
            .addOnSuccessListener { result ->

                val totalTerjual = mutableMapOf<String, Int>()

                for (doc in result.documents) {
                    val namaProduk = doc.getString("namaProduk") ?: ""
                    val jumlah = doc.getLong("jumlah")?.toInt() ?: 0

                    if (namaProduk.isNotBlank() && jumlah > 0) {
                        totalTerjual[namaProduk] =
                            (totalTerjual[namaProduk] ?: 0) + jumlah
                    }
                }

                val produkTerlaris = totalTerjual.entries
                    .maxByOrNull { it.value }
                    ?.let { Pair(it.key, it.value) }

                onSuccess(produkTerlaris)
            }
            .addOnFailureListener { error ->
                onFailure(error)
            }
    }



    // MENYIMPAN FOTO PRODUK DALAM FORMAT BASE64
// TANPA MENGGUNAKAN FIREBASE STORAGE
    fun uploadFotoProduk(
        file: File,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        try {
            if (!file.exists()) {
                throw IllegalStateException("File foto tidak ditemukan")
            }

            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                ?: throw IllegalStateException("Foto tidak dapat dibaca")

            // Batasi ukuran foto agar aman untuk Firestore
            val ukuranMaksimal = 800
            val skala = minOf(
                ukuranMaksimal.toFloat() / bitmap.width,
                ukuranMaksimal.toFloat() / bitmap.height,
                1f
            )

            val bitmapKecil = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * skala).toInt().coerceAtLeast(1),
                (bitmap.height * skala).toInt().coerceAtLeast(1),
                true
            )

            val outputStream = ByteArrayOutputStream()

            bitmapKecil.compress(
                Bitmap.CompressFormat.JPEG,
                60,
                outputStream
            )

            val fotoBase64 = Base64.encodeToString(
                outputStream.toByteArray(),
                Base64.NO_WRAP
            )

            if (fotoBase64.length > 700000) {
                throw IllegalStateException(
                    "Ukuran foto masih terlalu besar. Pilih foto lain."
                )
            }

            onSuccess("data:image/jpeg;base64,$fotoBase64")

            bitmap.recycle()

            if (bitmapKecil !== bitmap) {
                bitmapKecil.recycle()
            }

        } catch (e: Exception) {
            onFailure(e)
        }
    }

}
