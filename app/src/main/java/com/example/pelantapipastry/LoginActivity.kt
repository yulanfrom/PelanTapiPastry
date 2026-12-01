package com.example.pelantapipastry

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import android.view.View
import android.widget.ProgressBar
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnTogglePassword = findViewById<ImageView>(R.id.btnTogglePassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
        val progressLogin = findViewById<ProgressBar>(R.id.progressLogin)

        var isPasswordVisible = false

        // FITUR SHOW/HIDE PASSWORD
        btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            val selection = etPassword.selectionEnd
            if (isPasswordVisible) {
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                btnTogglePassword.setImageResource(android.R.drawable.ic_menu_manage)
            } else {
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                btnTogglePassword.setImageResource(android.R.drawable.ic_menu_view)
            }
            etPassword.setSelection(selection)
        }

        // TOMBOL LOGIN
        btnLogin.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            // VALIDASI INPUT
            when {

                email.isEmpty() -> {
                    etEmail.error =
                        getString(R.string.error_email_kosong)
                }

                password.isEmpty() -> {
                    etPassword.error =
                        getString(R.string.error_password_kosong)
                }

                else -> {

                    btnLogin.isEnabled = false
                    btnLogin.text = getString(R.string.login_memeriksa)
                    progressLogin.visibility = View.VISIBLE

                    // PROSES FIREBASE LOGIN
                    auth.signInWithEmailAndPassword(
                        email,
                        password
                    ).addOnCompleteListener { task ->
                        progressLogin.visibility = View.GONE


                        if (task.isSuccessful) {

                            Toast.makeText(
                                this,
                                getString(R.string.login_berhasil),
                                Toast.LENGTH_SHORT
                            ).show()

                            startActivity(
                                Intent(this, MainActivity::class.java)
                            )

                            finish()

                        } else {

                            btnLogin.isEnabled = true
                            btnLogin.text = getString(R.string.masuk)

                            Toast.makeText(
                                this,
                                task.exception?.localizedMessage
                                    ?: getString(R.string.login_gagal),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        // MENU DAFTAR AKUN
        tvRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }
    }
}
