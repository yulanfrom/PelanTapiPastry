
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class RiwayatStokActivity : AppCompatActivity() {

    private lateinit var firebaseRepository: FirebaseRepository
    private lateinit var rvRiwayat: RecyclerView
    private lateinit var tvEmptyRiwayat: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_stok)

        firebaseRepository = FirebaseRepository()

        rvRiwayat = findViewById(R.id.rvRiwayatStok)
        tvEmptyRiwayat = findViewById(R.id.tvEmptyRiwayat)

        rvRiwayat.layoutManager = LinearLayoutManager(this)

        // BOTTOM NAVIGATION
        val bottomNavigation =
            findViewById<BottomNavigationView>(R.id.bottomNavigation)

        bottomNavigation.selectedItemId = R.id.menu_riwayat

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.menu_beranda -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    true
                }

                R.id.menu_inventaris -> {
                    startActivity(
                        Intent(this, ProdukActivity::class.java)
                    )
                    true
                }

                R.id.menu_riwayat -> true

                else -> false
            }
        }

        tampilkanRiwayat()
    }

    // MENGAMBIL RIWAYAT STOK DARI FIRESTORE
    private fun tampilkanRiwayat() {

        firebaseRepository.getAllRiwayat(
            onSuccess = { daftarRiwayat ->

                if (daftarRiwayat.isEmpty()) {

                    rvRiwayat.visibility = View.GONE
                    tvEmptyRiwayat.visibility = View.VISIBLE

                } else {

                    rvRiwayat.visibility = View.VISIBLE
                    tvEmptyRiwayat.visibility = View.GONE

                    val adapter = RiwayatStokAdapter(daftarRiwayat)
                    rvRiwayat.adapter = adapter
                }
            },
            onFailure = { error ->

                Toast.makeText(
                    this,
                    error.message ?: "Gagal memuat riwayat stok",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    override fun onResume() {
        super.onResume()

        if (::firebaseRepository.isInitialized) {
            tampilkanRiwayat()
        }
    }
}
