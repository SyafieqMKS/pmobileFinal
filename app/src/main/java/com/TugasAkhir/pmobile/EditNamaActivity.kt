package com.TugasAkhir.pmobile

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityEditNamaBinding
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth

class EditNamaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditNamaBinding
    private var namaAsli: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditNamaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        loadCurrentName()

        binding.btnSimpan.setOnClickListener {
            updateNama()
        }

        binding.btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun loadCurrentName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Log.e("EditNamaActivity", "User ID is null")
            Toast.makeText(this, "User tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("EditNamaActivity", "Loading name for UID: $uid")

        FirebaseUtil.db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    namaAsli = document.getString("name") ?: ""
                    Log.d("EditNamaActivity", "Loaded name: $namaAsli")

                    binding.etNama.setText(namaAsli)
                    binding.etNama.setSelection(namaAsli.length)
                } else {
                    Log.e("EditNamaActivity", "Document does not exist")
                    Toast.makeText(this, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { error ->
                Log.e("EditNamaActivity", "Error loading name: ${error.message}")
                Toast.makeText(this, "Gagal memuat data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateNama() {
        val namaBaru = binding.etNama.text.toString().trim()

        if (namaBaru.isEmpty()) {
            Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (namaBaru == namaAsli) {
            Toast.makeText(this, "Tidak ada perubahan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "User tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("EditNamaActivity", "Updating name to: $namaBaru")

        FirebaseUtil.db.collection("users")
            .document(uid)
            .update("name", namaBaru)
            .addOnSuccessListener {
                Log.d("EditNamaActivity", "Name updated successfully")
                Toast.makeText(this, "Nama berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { error ->
                Log.e("EditNamaActivity", "Failed to update name: ${error.message}")
                Toast.makeText(this, "Gagal memperbarui: ${error.message}", Toast.LENGTH_LONG).show()
            }
    }
}