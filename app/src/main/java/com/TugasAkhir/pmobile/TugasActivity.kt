package com.TugasAkhir.pmobile.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.TugasAkhir.pmobile.adapter.TugasAdapter
import com.TugasAkhir.pmobile.databinding.ActivityTugasBinding
import com.TugasAkhir.pmobile.model.Tugas
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth

class TugasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTugasBinding
    private val list = arrayListOf<Tugas>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        loadData()
    }

    private fun loadData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            // Jika user tidak login, tampilkan empty state
            binding.tvEmpty?.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
            return
        }

        // Filter berdasarkan userId DAN status selesai = false
        FirebaseUtil.db.collection("tugas")
            .whereEqualTo("userId", userId)
            .whereEqualTo("selesai", false)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                list.clear()

                value?.forEach { doc ->
                    val tugas = doc.toObject(Tugas::class.java)
                    tugas.id = doc.id
                    list.add(tugas)
                }

                // Tampilkan data atau empty state
                if (list.isEmpty()) {
                    binding.tvEmpty?.visibility = View.VISIBLE
                    binding.recyclerView.visibility = View.GONE
                } else {
                    binding.tvEmpty?.visibility = View.GONE
                    binding.recyclerView.visibility = View.VISIBLE
                    binding.recyclerView.adapter = TugasAdapter(list, this)
                }
            }
    }
}