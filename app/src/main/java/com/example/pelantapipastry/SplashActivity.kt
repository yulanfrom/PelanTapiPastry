package com.example.pelantapipastry

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import com.google.android.material.progressindicator.LinearProgressIndicator

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val cardLogoSplash = findViewById<MaterialCardView>(R.id.cardLogoSplash)
        val tvBrandSplash = findViewById<TextView>(R.id.tvBrandSplash)
        val tvTaglineSplash = findViewById<TextView>(R.id.tvTaglineSplash)
        val progressBarSplash = findViewById<LinearProgressIndicator>(R.id.progressBarSplash)

        // 1. ANIMASI LOGO MEMANTUL (BOUNCE / OVERSHOOT EFFECT)
        cardLogoSplash.scaleX = 0.5f
        cardLogoSplash.scaleY = 0.5f
        cardLogoSplash.alpha = 0f

        cardLogoSplash.animate()
            .scaleX(1.0f)
            .scaleY(1.0f)
            .alpha(1.0f)
            .setDuration(900)
            .setInterpolator(OvershootInterpolator(1.8f))
            .start()

        // ANIMASI FADE-IN UNTUK TEKS BRAND
        tvBrandSplash.alpha = 0f
        tvTaglineSplash.alpha = 0f

        tvBrandSplash.animate()
            .alpha(1.0f)
            .setDuration(600)
            .setStartDelay(300)
            .start()

        tvTaglineSplash.animate()
            .alpha(1.0f)
            .setDuration(600)
            .setStartDelay(400)
            .start()

        // 2. ANIMASI LOADING GARIS MEMANJANG (LINEAR PROGRESS BAR) DARI 0% KE 100% SELAMA 2.5 DETIK
        val progressAnimator = ObjectAnimator.ofInt(progressBarSplash, "progress", 0, 1000)
        progressAnimator.duration = 2500
        progressAnimator.interpolator = LinearInterpolator()
        progressAnimator.start()

        // 3. NAVIGASI OTOMATIS KE MAINACTIVITY SETELAH 2.5 DETIK DENGAN TRANSISI FADE
        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                val intent = Intent(this@SplashActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
                @Suppress("DEPRECATION")
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }, 2500)
    }
}
