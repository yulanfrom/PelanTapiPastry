
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import java.text.NumberFormat
import java.util.Locale
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository

    private lateinit var tvTotalProduk: TextView
    private lateinit var tvTotalStok: TextView
    private lateinit var tvStokMenipis: TextView
    private lateinit var tvTotalPenjualan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser

        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        firebaseRepository = FirebaseRepository()

        // NOTIFIKASI / IN-APP NOTIFICATION CENTER
        val btnNotificationBell = findViewById<View>(R.id.btnNotificationBell)

        btnNotificationBell.setOnClickListener {
            val bottomSheet = NotificationBottomSheet()
            bottomSheet.show(supportFragmentManager, "NotificationBottomSheet")
        }

        // PROFIL AKUN
        val cardProfile =
            findViewById<com.google.android.material.card.MaterialCardView>(
                R.id.cardProfile
            )

        cardProfile.setOnClickListener {
            tampilkanDialogProfil()
        }

        // SIDEBAR
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawerLayout)
        val navigationDrawer =
            findViewById<NavigationView>(R.id.navigationDrawer)
        val btnMenuDrawer = findViewById<View>(R.id.btnMenuDrawer)

        btnMenuDrawer.setOnClickListener {
            drawerLayout.openDrawer(androidx.core.view.GravityCompat.START)
        }

        // NAVIGASI SIDEBAR
        navigationDrawer.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.drawer_beranda -> {
                    drawerLayout.closeDrawers()
                }

                R.id.drawer_inventaris -> {
                    startActivity(
                        Intent(this, ProdukActivity::class.java)
                    )
                }

                R.id.drawer_riwayat_stok -> {
                    startActivity(
                        Intent(this, RiwayatStokActivity::class.java)
                    )
                }

                R.id.drawer_riwayat_penjualan -> {
                    startActivity(
                        Intent(this, RiwayatPenjualanActivity::class.java)
                    )
                }

                R.id.drawer_laporan -> {
                    startActivity(
                        Intent(this, LaporanPenjualanActivity::class.java)
                    )
                }

                R.id.drawer_logout -> {
                    drawerLayout.closeDrawers()
                    tampilkanDialogLogout()
                }
            }

            drawerLayout.closeDrawers()
            true
        }

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.setItemActiveIndicatorColor(
            android.content.res.ColorStateList.valueOf(
                android.graphics.Color.parseColor("#FCE8E8")
            )
        )

        bottomNavigation.selectedItemId = R.id.menu_beranda

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.menu_beranda -> true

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

                R.id.menu_laporan -> {
                    startActivity(
                        Intent(this, LaporanPenjualanActivity::class.java)
                    )
                    true
                }

                else -> false
            }
        }

        // NOTIFIKASI
        NotificationHelper.buatNotificationChannel(this)

        if (Build.VERSION.SDK_INT >= 33) {

            if (
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        // KOMPONEN DASHBOARD
        val tvSelamatDatang =
            findViewById<TextView>(R.id.tvSelamatDatang)

        tvTotalProduk =
            findViewById(R.id.tvTotalProduk)

        tvTotalStok =
            findViewById(R.id.tvTotalStok)

        tvStokMenipis =
            findViewById(R.id.tvStokMenipis)

        tvTotalPenjualan =
            findViewById(R.id.tvTotalPenjualan)

        tvSelamatDatang.text = getString(
            R.string.halo_pengguna,
            user.displayName ?: getString(R.string.admin_default)
        )

        val btnBukaKasir =
            findViewById<com.google.android.material.button.MaterialButton>(
                R.id.btnBukaKasir
            )

        val btnInventaris =
            findViewById<Button>(R.id.btnInventaris)

        val btnLogout =
            findViewById<com.google.android.material.button.MaterialButton>(
                R.id.btnLogout
            )

        btnLogout.setOnClickListener {
            tampilkanDialogLogout()
        }

        btnInventaris.setOnClickListener {
            startActivity(
                Intent(this, ProdukActivity::class.java)
            )
        }

        btnBukaKasir.setOnClickListener {
            startActivity(
                Intent(this, KasirActivity::class.java)
            )
        }

        // MEMUAT DASHBOARD DARI FIRESTORE
        updateDashboard()
    }

    // DIALOG PROFIL AKUN
    private fun tampilkanDialogProfil() {

        val user = FirebaseAuth.getInstance().currentUser
        val nama = user?.displayName ?: "Admin"
        val email = user?.email ?: "Email tidak tersedia"

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Profil Akun 👩🏻‍🍳")
            .setMessage(
                "Nama Pengguna\n$nama\n\n" +
                        "Email Akun\n$email\n\n" +
                        "Pelan Tapi PASTRY"
            )
            .setPositiveButton("Tutup") { dialog, _ ->
                dialog.dismiss()
            }
            .setNegativeButton("Keluar") { _, _ ->
                tampilkanDialogLogout()
            }
            .show()
    }

    // DIALOG LOGOUT
    private fun tampilkanDialogLogout() {

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(R.string.keluar)
            .setMessage(R.string.konfirmasi_logout)
            .setNegativeButton(R.string.batal) { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton(R.string.ya_keluar) { _, _ ->

                FirebaseAuth.getInstance().signOut()

                val intent = Intent(this, LoginActivity::class.java)
                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
                finish()
            }
            .show()
    }

    // MEMPERBARUI DASHBOARD DARI FIRESTORE
    private fun updateDashboard() {

        // MENGAMBIL DATA PRODUK
        firebaseRepository.getProduk(
            onSuccess = { daftarProduk ->

                val totalProduk = daftarProduk.size
                val totalStok = daftarProduk.sumOf { it.stok }
                val stokMenipis = daftarProduk.count { it.stok <= 5 }

                tvTotalProduk.text = totalProduk.toString()
                tvTotalStok.text = totalStok.toString()
                tvStokMenipis.text = stokMenipis.toString()
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    "Gagal memuat data produk: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )

        // MENGAMBIL DATA PENJUALAN
        firebaseRepository.getPenjualan(
            onSuccess = { daftarPenjualan ->

                val totalPenjualan = daftarPenjualan.sumOf {
                    it.totalPembayaran
                }

                val formatRupiah = NumberFormat.getCurrencyInstance(
                    Locale("id", "ID")
                )

                tvTotalPenjualan.text =
                    formatRupiah.format(totalPenjualan)
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    "Gagal memuat data penjualan: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        )
    }

    // MEMUAT ULANG DASHBOARD SAAT KEMBALI KE HALAMAN
    override fun onResume() {
        super.onResume()

        if (::firebaseRepository.isInitialized) {
            updateDashboard()
        }
        updateNotificationBadge()
    }

    private fun updateNotificationBadge() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val count = AppDatabase.getDatabase(this@MainActivity).notificationDao().getUnreadCount()
                withContext(Dispatchers.Main) {
                    val tvNotificationBadge = findViewById<View>(R.id.tvNotificationBadge)
                    if (count > 0) {
                        tvNotificationBadge.visibility = View.VISIBLE
                    } else {
                        tvNotificationBadge.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // IZIN NOTIFIKASI
    private val requestNotificationPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                NotificationHelper.buatNotificationChannel(this)
            }
        }
}
