package com.TugasAkhir.pmobile.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityEditTugasBinding
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import java.text.SimpleDateFormat
import java.util.*

class EditTugasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditTugasBinding
    private var tugasId: String = ""
    private var selectedDate: String = ""
    private var selectedTime: String = ""
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditTugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Ambil data dari intent
        tugasId = intent.getStringExtra("TUGAS_ID") ?: ""
        binding.etNama.setText(intent.getStringExtra("NAMA_TUGAS"))
        binding.etDeskripsi.setText(intent.getStringExtra("DESKRIPSI"))

        // Parse deadline lama untuk ditampilkan
        val oldDeadline = intent.getStringExtra("DEADLINE") ?: ""
        if (oldDeadline.isNotEmpty()) {
            // Parsing format "Senin, 30 Des 2025 - 14:30 WIB"
            val parts = oldDeadline.split(" - ")
            if (parts.size == 2) {
                selectedDate = parts[0]
                selectedTime = parts[1]
                binding.tvTanggal.text = selectedDate
                binding.tvJam.text = selectedTime
                binding.tvTanggal.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
                binding.tvJam.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
            }
        }

        // Date Picker
        binding.layoutTanggal.setOnClickListener {
            showDatePicker()
        }

        // Time Picker
        binding.layoutJam.setOnClickListener {
            showTimePicker()
        }

        // Simpan
        binding.btnSimpan.setOnClickListener {
            updateTugas()
        }
    }

    private fun showDatePicker() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                calendar.set(selectedYear, selectedMonth, selectedDay)

                val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
                selectedDate = dateFormat.format(calendar.time)

                binding.tvTanggal.text = selectedDate
                binding.tvTanggal.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
            },
            year, month, day
        )

        datePickerDialog.show()
    }

    private fun showTimePicker() {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                selectedTime = String.format("%02d:%02d WIB", selectedHour, selectedMinute)

                binding.tvJam.text = selectedTime
                binding.tvJam.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
            },
            hour, minute, true
        )

        timePickerDialog.show()
    }

    private fun updateTugas() {
        val nama = binding.etNama.text.toString()
        val deskripsi = binding.etDeskripsi.text.toString()

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama tugas tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal dan jam deadline", Toast.LENGTH_SHORT).show()
            return
        }

        val deadline = "$selectedDate - $selectedTime"

        val updates = hashMapOf<String, Any>(
            "namaTugas" to nama,
            "deadline" to deadline,
            "deskripsi" to deskripsi
        )

        FirebaseUtil.db.collection("tugas").document(tugasId)
            .update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui tugas", Toast.LENGTH_SHORT).show()
            }
    }
}