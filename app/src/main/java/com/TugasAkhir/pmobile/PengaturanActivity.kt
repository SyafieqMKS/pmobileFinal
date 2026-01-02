package com.TugasAkhir.pmobile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.activity.KelolaJadwalActivity
import com.TugasAkhir.pmobile.activity.MainActivity
import com.TugasAkhir.pmobile.databinding.ActivityPengaturanBinding
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserProfile()
        setupMenuListeners()
        setupBottomNavigation()
    }

    private fun setupMenuListeners() {
        // Ubah Nama
        binding.menuUbahNama.setOnClickListener {
            Log.d("PengaturanActivity", "Ubah Nama clicked")
            startActivity(Intent(this, EditNamaActivity::class.java))
        }

        // Kelola Jadwal
        binding.menuKelolaJadwal.setOnClickListener {
            Log.d("PengaturanActivity", "Kelola Jadwal clicked")
            startActivity(Intent(this, KelolaJadwalActivity::class.java))
        }

        // Logout
        binding.menuLogout.setOnClickListener {
            Log.d("PengaturanActivity", "Logout clicked")
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun setupBottomNavigation() {
        // Bottom Navigation - Home
        binding.navHome.setOnClickListener {
            Log.d("PengaturanActivity", "Home clicked")
            // Kembali ke MainActivity
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // Bottom Navigation - Pengaturan (sudah di sini, tidak perlu action)
        binding.navPengaturan.setOnClickListener {
            Log.d("PengaturanActivity", "Already on Pengaturan")
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Log.e("PengaturanActivity", "User ID is null")
            binding.tvNamaPengguna.text = "Nama Pengguna"
            return
        }

        Log.d("PengaturanActivity", "Loading user profile for UID: $uid")

        FirebaseUtil.db.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("PengaturanActivity", "Error loading profile: ${error.message}")
                    binding.tvNamaPengguna.text = "Nama Pengguna"
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val nama = snapshot.getString("name") ?: "Nama Pengguna"
                    Log.d("PengaturanActivity", "Loaded name: $nama")
                    binding.tvNamaPengguna.text = nama
                } else {
                    Log.e("PengaturanActivity", "Document does not exist")
                    binding.tvNamaPengguna.text = "Nama Pengguna"
                }
            }
    }
}