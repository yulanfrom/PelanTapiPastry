# 🥐 Pelan Tapi PASTRY

**Aplikasi Manajemen Penjualan dan Inventaris Pastry Berbasis Android**

Pelan Tapi PASTRY merupakan aplikasi Android yang dirancang untuk membantu pengelolaan usaha pastry, mulai dari pendataan produk, pengelolaan stok, transaksi penjualan, hingga pemantauan laporan penjualan.

Aplikasi ini dikembangkan menggunakan Kotlin dengan integrasi Firebase untuk mendukung pengelolaan data pengguna dan data aplikasi.

## ✨ Fitur Aplikasi

### 1. Autentikasi Pengguna
- Registrasi akun.
- Login menggunakan email dan password.
- Pengelolaan sesi pengguna.
- Logout akun.

### 2. Manajemen Produk
- Menambahkan produk pastry.
- Mengubah informasi produk.
- Menghapus produk.
- Menampilkan detail produk.
- Menambahkan foto produk melalui kamera atau galeri.
- Pencarian produk.

### 3. Manajemen Stok
- Menambah dan mengurangi stok produk.
- Mencatat riwayat perubahan stok.
- Melihat informasi persediaan produk.

### 4. Kasir dan Transaksi
- Memilih produk untuk dimasukkan ke keranjang.
- Mengatur jumlah pembelian.
- Menghitung total pembayaran.
- Memproses pembayaran tunai.
- Menghitung uang kembalian.
- Memperbarui stok setelah transaksi.

### 5. Riwayat dan Laporan
- Melihat riwayat penjualan.
- Melihat detail transaksi.
- Melihat riwayat stok.
- Menampilkan laporan penjualan.

### 6. Notifikasi
- Menampilkan notifikasi terkait aktivitas aplikasi.

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman |
| Android Studio | IDE pengembangan |
| XML | Desain antarmuka |
| Firebase Authentication | Autentikasi pengguna |
| Firebase Firestore | Penyimpanan data |
| Firebase Storage | Penyimpanan foto produk |
| Room Database | Penyimpanan data lokal |
| RecyclerView | Menampilkan daftar data |
| Material Components | Komponen antarmuka |

## 📱 Informasi Aplikasi

- **Nama:** Pelan Tapi PASTRY
- **Platform:** Android
- **Package Name:** `com.example.pelantapipastry`
- **Bahasa Pemrograman:** Kotlin
- **Minimum SDK:** Android 10 (API 29)
- **Target SDK:** API 37

## 🚀 Cara Menjalankan Aplikasi

1. Clone repositori ini:

   ```bash
   git clone https://github.com/yulanfrom/PelanTapiPastry.git
   ```

2. Buka project menggunakan Android Studio.
3. Tunggu proses Gradle Sync selesai.
4. Pastikan konfigurasi Firebase tersedia pada `app/google-services.json`.
5. Jika menggunakan Firebase milik sendiri, daftarkan aplikasi Android dengan package name `com.example.pelantapipastry`, lalu aktifkan Firebase Authentication, Firestore, dan Storage sesuai kebutuhan aplikasi.
6. Jalankan aplikasi menggunakan emulator atau perangkat Android.

## 👩‍💻 Pengembang

**Yulandari Oktavia Hasibuan**

Mahasiswa Teknik Informatika  
Universitas Malikussaleh

## 📌 Repository

[GitHub - PelanTapiPastry](https://github.com/yulanfrom/PelanTapiPastry)

---

*Pelan Tapi PASTRY — Mengelola usaha pastry dengan lebih mudah dan terorganisir.* 🥐
