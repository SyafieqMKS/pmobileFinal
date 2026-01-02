package com.TugasAkhir.pmobile.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.TugasAkhir.pmobile.databinding.ActivityTambahTugasBinding
import com.TugasAkhir.pmobile.model.Tugas
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class TambahTugasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahTugasBinding
    private var selectedDate: String = ""
    private var selectedTime: String = ""
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahTugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tombol back
        binding.btnBack.setOnClickListener {
            finish()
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
            saveTugas()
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

                // Format: Senin, 30 Des 2025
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
                // Format: 14:30 WIB
                selectedTime = String.format("%02d:%02d WIB", selectedHour, selectedMinute)

                binding.tvJam.text = selectedTime
                binding.tvJam.setTextColor(getColor(com.TugasAkhir.pmobile.R.color.text_primary))
            },
            hour, minute, true
        )

        timePickerDialog.show()
    }

    private fun saveTugas() {
        val nama = binding.etNama.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        // Validasi
        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama tugas tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal dan jam deadline", Toast.LENGTH_SHORT).show()
            return
        }

        // Ambil userId dari user yang sedang login
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            Toast.makeText(this, "User tidak terdeteksi", Toast.LENGTH_SHORT).show()
            return
        }

        // Gabungkan tanggal dan jam
        val deadline = "$selectedDate - $selectedTime"

        val tugas = Tugas(
            userId = userId,
            namaTugas = nama,
            deadline = deadline,
            deskripsi = deskripsi,
            selesai = false
        )

        FirebaseUtil.db.collection("tugas").add(tugas)
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal menambahkan tugas", Toast.LENGTH_SHORT).show()
            }
    }
}