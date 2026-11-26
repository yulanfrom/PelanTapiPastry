
package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etKonfirmasiPassword =
            findViewById<EditText>(R.id.etKonfirmasiPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        // TOMBOL REGISTER
        btnRegister.setOnClickListener {

            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val konfirmasiPassword =
                etKonfirmasiPassword.text.toString()

            // VALIDASI INPUT
            when {

                nama.isEmpty() -> {
                    etNama.error =
                        getString(R.string.error_nama_kosong)
                }

                email.isEmpty() -> {
                    etEmail.error =
                        getString(R.string.error_email_kosong)
                }

                !android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches() -> {
                    etEmail.error =
                        getString(R.string.error_format_email)
                }

                password.length < 6 -> {
                    etPassword.error =
                        getString(R.string.error_password_minimal)
                }

                konfirmasiPassword.isEmpty() -> {
                    etKonfirmasiPassword.error =
                        getString(R.string.error_konfirmasi_password_kosong)
                }

                password != konfirmasiPassword -> {
                    etKonfirmasiPassword.error =
                        getString(R.string.error_password_tidak_sama)
                }

                else -> {

                    btnRegister.isEnabled = false
                    btnRegister.text =
                        getString(R.string.register_memproses)

                    // MEMBUAT AKUN FIREBASE
                    auth.createUserWithEmailAndPassword(
                        email,
                        password
                    ).addOnCompleteListener { task ->

                        if (task.isSuccessful) {

                            // MENYIMPAN NAMA PENGGUNA
                            val profileUpdates =
                                UserProfileChangeRequest.Builder()
                                    .setDisplayName(nama)
                                    .build()

                            auth.currentUser
                                ?.updateProfile(profileUpdates)
                                ?.addOnCompleteListener {

                                    Toast.makeText(
                                        this,
                                        getString(R.string.register_berhasil),
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    startActivity(
                                        Intent(
                                            this,
                                            LoginActivity::class.java
                                        )
                                    )

                                    finish()
                                }

                        } else {

                            btnRegister.isEnabled = true
                            btnRegister.text =
                                getString(R.string.daftar_sekarang)

                            Toast.makeText(
                                this,
                                task.exception?.localizedMessage
                                    ?: getString(R.string.register_gagal),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        // MENU KEMBALI KE LOGIN
        tvLogin.setOnClickListener {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
            finish()
        }
    }
}
