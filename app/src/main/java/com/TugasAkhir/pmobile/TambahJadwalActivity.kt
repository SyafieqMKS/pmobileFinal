package com.TugasAkhir.pmobile.activity

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityTambahJadwalBinding
import com.TugasAkhir.pmobile.model.Jadwal
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth
import java.util.*

class TambahJadwalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahJadwalBinding
    private var selectedHari: String = ""
    private var jamMulai: String = ""
    private var jamSelesai: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahJadwalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        setupSpinnerHari()

        binding.layoutJamMulai.setOnClickListener {
            showTimePicker(true)
        }

        binding.layoutJamSelesai.setOnClickListener {
            showTimePicker(false)
        }

        binding.btnSimpan.setOnClickListener {
            saveJadwal()
        }
    }

    private fun setupSpinnerHari() {
        val hariList = listOf("Pilih Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, hariList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerHari.adapter = adapter

        binding.spinnerHari.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedHari = if (position > 0) hariList[position] else ""
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedHari = ""
            }
        }
    }

    private fun showTimePicker(isJamMulai: Boolean) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                val time = String.format("%02d:%02d", selectedHour, selectedMinute)

                if (isJamMulai) {
                    jamMulai = time
                    binding.tvJamMulai.text = time
                    binding.tvJamMulai.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
                } else {
                    jamSelesai = time
                    binding.tvJamSelesai.text = time
                    binding.tvJamSelesai.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
                }
            },
            hour, minute, true
        )

        timePickerDialog.show()
    }

    private fun saveJadwal() {
        val mataKuliah = binding.etMatkul.text.toString().trim()
        val ruangan = binding.etRuangan.text.toString().trim()

        // Validasi
        if (mataKuliah.isEmpty()) {
            Toast.makeText(this, "Nama mata kuliah tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedHari.isEmpty()) {
            Toast.makeText(this, "Pilih hari kuliah", Toast.LENGTH_SHORT).show()
            return
        }

        if (jamMulai.isEmpty() || jamSelesai.isEmpty()) {
            Toast.makeText(this, "Pilih jam mulai dan selesai", Toast.LENGTH_SHORT).show()
            return
        }

        if (ruangan.isEmpty()) {
            Toast.makeText(this, "Ruangan tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        // Ambil userId dari user yang sedang login
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "User tidak terdeteksi", Toast.LENGTH_SHORT).show()
            return
        }

        val jadwal = Jadwal(
            userId = userId,
            mataKuliah = mataKuliah,
            hari = selectedHari,
            jamMulai = jamMulai,
            jamSelesai = jamSelesai,
            ruangan = ruangan
        )

        FirebaseUtil.db.collection("jadwal").add(jadwal)
            .addOnSuccessListener {
                Toast.makeText(this, "Jadwal berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menambahkan jadwal", Toast.LENGTH_SHORT).show()
            }
    }
}