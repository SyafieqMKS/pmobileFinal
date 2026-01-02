package com.TugasAkhir.pmobile

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.activity.MainActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Delay 2 detik, lalu cek status login
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserLogin()
        }, 2000) // 2 detik
    }

    private fun checkUserLogin() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // User sudah login → ke MainActivity
            startActivity(Intent(this, MainActivity::class.java))
        } else {
            // User belum login → ke LoginActivity
            startActivity(Intent(this, LoginActivity::class.java))
        }

        finish()
    }
}
