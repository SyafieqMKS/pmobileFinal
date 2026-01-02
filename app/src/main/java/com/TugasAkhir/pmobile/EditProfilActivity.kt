package com.TugasAkhir.pmobile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityEditProfilBinding
import com.google.firebase.auth.FirebaseAuth
import com.TugasAkhir.pmobile.utils.FirebaseUtil

class EditProfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserProfile()

        binding.btnUbahNama.setOnClickListener {
            startActivity(Intent(this, EditNamaActivity::class.java))
        }

        binding.btnUbahFoto.setOnClickListener {
            // Placeholder (foto belum upload)
        }
    }

    private fun loadUserProfile() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseUtil.db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {
                binding.tvNama.text = it.getString("name") ?: "Nama Pengguna"
            }
    }
}
