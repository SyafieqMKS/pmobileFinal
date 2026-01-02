package com.TugasAkhir.pmobile.activity

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityEditJadwalBinding
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import java.util.*

class EditJadwalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditJadwalBinding
    private var jadwalId: String = ""
    private var selectedHari: String = ""
    private var jamMulai: String = ""
    private var jamSelesai: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditJadwalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Ambil data dari intent
        jadwalId = intent.getStringExtra("JADWAL_ID") ?: ""
        binding.etMatkul.setText(intent.getStringExtra("MATA_KULIAH"))
        binding.etRuangan.setText(intent.getStringExtra("RUANGAN"))

        val oldHari = intent.getStringExtra("HARI") ?: ""
        jamMulai = intent.getStringExtra("JAM_MULAI") ?: ""
        jamSelesai = intent.getStringExtra("JAM_SELESAI") ?: ""

        setupSpinnerHari(oldHari)

        // Tampilkan jam yang ada
        if (jamMulai.isNotEmpty()) {
            binding.tvJamMulai.text = jamMulai
            binding.tvJamMulai.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
        }
        if (jamSelesai.isNotEmpty()) {
            binding.tvJamSelesai.text = jamSelesai
            binding.tvJamSelesai.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
        }

        // Jam Mulai Picker
        binding.layoutJamMulai.setOnClickListener {
            showTimePicker(true)
        }

        // Jam Selesai Picker
        binding.layoutJamSelesai.setOnClickListener {
            showTimePicker(false)
        }

        // Simpan
        binding.btnSimpan.setOnClickListener {
            updateJadwal()
        }
    }

    private fun setupSpinnerHari(currentHari: String) {
        val hariList = listOf("Pilih Hari", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, hariList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerHari.adapter = adapter

        // Set posisi spinner sesuai hari yang dipilih
        val position = hariList.indexOf(currentHari)
        if (position > 0) {
            binding.spinnerHari.setSelection(position)
            selectedHari = currentHari
        }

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

    private fun updateJadwal() {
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

        val updates = hashMapOf<String, Any>(
            "mataKuliah" to mataKuliah,
            "hari" to selectedHari,
            "jamMulai" to jamMulai,
            "jamSelesai" to jamSelesai,
            "ruangan" to ruangan
        )

        FirebaseUtil.db.collection("jadwal").document(jadwalId)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Jadwal berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui jadwal", Toast.LENGTH_SHORT).show()
            }
    }
}