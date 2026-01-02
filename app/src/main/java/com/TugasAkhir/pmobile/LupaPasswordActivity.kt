package com.TugasAkhir.pmobile

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityLupaPasswordBinding
import com.google.firebase.auth.FirebaseAuth

class LupaPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLupaPasswordBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLupaPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnKirim.setOnClickListener {
            sendPasswordResetEmail()
        }
    }

    private fun sendPasswordResetEmail() {
        val email = binding.etEmail.text.toString().trim()

        // Validasi email
        if (email.isEmpty()) {
            Toast.makeText(this, "Masukkan email Anda", Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        // Disable button sementara
        binding.btnKirim.isEnabled = false
        binding.btnKirim.text = "Mengirim..."

        Log.d("LupaPassword", "Attempting to send reset email to: $email")

        // Kirim email reset password
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Log.d("LupaPassword", "Reset email sent successfully")

                // Tampilkan dialog sukses
                showSuccessDialog(email)
            }
            .addOnFailureListener { exception ->
                Log.e("LupaPassword", "Failed to send reset email: ${exception.message}")

                // Reset button
                binding.btnKirim.isEnabled = true
                binding.btnKirim.text = "Kirim Link Reset Password"

                // Cek jenis error
                val errorMessage = when {
                    exception.message?.contains("no user record", ignoreCase = true) == true -> {
                        "Email tidak terdaftar"
                    }
                    exception.message?.contains("network", ignoreCase = true) == true -> {
                        "Tidak ada koneksi internet"
                    }
                    else -> {
                        "Gagal mengirim email: ${exception.message}"
                    }
                }

                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
    }

    private fun showSuccessDialog(email: String) {
        AlertDialog.Builder(this)
            .setTitle("Email Terkirim!")
            .setMessage("Link reset password telah dikirim ke $email\n\nSilakan cek inbox atau folder spam Anda.")
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                finish() // Kembali ke LoginActivity
            }
            .setCancelable(false)
            .show()
    }
}