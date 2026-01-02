package com.TugasAkhir.pmobile.activity

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.TugasAkhir.pmobile.adapter.JadwalAdapter
import com.TugasAkhir.pmobile.databinding.ActivityJadwalBinding
import com.TugasAkhir.pmobile.model.Jadwal
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth
import androidx.cardview.widget.CardView
import android.widget.TextView
import com.google.firebase.auth.R
import androidx.core.content.ContextCompat


class JadwalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJadwalBinding
    private val jadwalList = arrayListOf<Jadwal>()
    private var selectedHari: String = "Senin"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJadwalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        setupHariButtons()
        loadJadwalByHari(selectedHari)
    }

    private fun setupHariButtons() {
        updateButtonStates(binding.btnSenin)

        binding.btnSenin.setOnClickListener {
            selectedHari = "Senin"
            updateButtonStates(binding.btnSenin)
            loadJadwalByHari(selectedHari)
        }

        binding.btnSelasa.setOnClickListener {
            selectedHari = "Selasa"
            updateButtonStates(binding.btnSelasa)
            loadJadwalByHari(selectedHari)
        }

        binding.btnRabu.setOnClickListener {
            selectedHari = "Rabu"
            updateButtonStates(binding.btnRabu)
            loadJadwalByHari(selectedHari)
        }

        binding.btnKamis.setOnClickListener {
            selectedHari = "Kamis"
            updateButtonStates(binding.btnKamis)
            loadJadwalByHari(selectedHari)
        }

        binding.btnJumat.setOnClickListener {
            selectedHari = "Jumat"
            updateButtonStates(binding.btnJumat)
            loadJadwalByHari(selectedHari)
        }

        binding.btnSabtu.setOnClickListener {
            selectedHari = "Sabtu"
            updateButtonStates(binding.btnSabtu)
            loadJadwalByHari(selectedHari)
        }
    }

    private fun updateButtonStates(selectedButton: View) {
        val buttons = listOf(
            binding.btnSenin, binding.btnSelasa, binding.btnRabu,
            binding.btnKamis, binding.btnJumat, binding.btnSabtu
        )

        buttons.forEach { button ->
            button.alpha = if (button == selectedButton) 1f else 0.5f
        }
    }




    private fun loadJadwalByHari(hari: String) {
        binding.tvHariTerpilih.text = hari

        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
            return
        }

        // Filter berdasarkan userId DAN hari
        FirebaseUtil.db.collection("jadwal")
            .whereEqualTo("userId", userId)
            .whereEqualTo("hari", hari)
            .addSnapshotListener { value, _ ->
                jadwalList.clear()

                value?.forEach { doc ->
                    val jadwal = doc.toObject(Jadwal::class.java)
                    jadwal.id = doc.id
                    jadwalList.add(jadwal)
                }

                jadwalList.sortBy { it.jamMulai }

                if (jadwalList.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.recyclerView.visibility = View.GONE
                } else {
                    binding.tvEmpty.visibility = View.GONE
                    binding.recyclerView.visibility = View.VISIBLE
                    binding.recyclerView.adapter = JadwalAdapter(jadwalList)
                }
            }
    }
}