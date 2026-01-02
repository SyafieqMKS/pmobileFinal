package com.TugasAkhir.pmobile.adapter

import android.app.AlertDialog
import android.content.Context
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.TugasAkhir.pmobile.R
import com.TugasAkhir.pmobile.databinding.ItemTugasSelesaiBinding
import com.TugasAkhir.pmobile.model.Tugas
import com.TugasAkhir.pmobile.utils.FirebaseUtil

class TugasSelesaiAdapter(
    private val list: List<Tugas>,
    private val context: Context
) : RecyclerView.Adapter<TugasSelesaiAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTugasSelesaiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTugasSelesaiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tugas = list[position]

        holder.binding.tvNamaTugas.text = tugas.namaTugas
        holder.binding.tvDeadline.text = tugas.deadline
        holder.binding.tvDeskripsi.text = tugas.deskripsi

        // Style untuk tugas selesai
        holder.binding.cardContainer.setBackgroundColor(
            ContextCompat.getColor(context, R.color.tugas_selesai)
        )

        // Text dengan strikethrough
        holder.binding.tvNamaTugas.paintFlags =
            holder.binding.tvNamaTugas.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        holder.binding.tvDeadline.paintFlags =
            holder.binding.tvDeadline.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        // Checkbox selalu checked dan disabled (tidak bisa diubah)
        holder.binding.checkboxSelesai.isChecked = true
        holder.binding.checkboxSelesai.isEnabled = false

        // Button Aktifkan Kembali (uncheck tugas)
        holder.binding.btnAktifkan.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Aktifkan Kembali")
                .setMessage("Pindahkan '${tugas.namaTugas}' ke Tugas Aktif?")
                .setPositiveButton("Ya") { _, _ ->
                    FirebaseUtil.db.collection("tugas").document(tugas.id)
                        .update("selesai", false)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas diaktifkan kembali", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // Button Hapus
        holder.binding.btnHapus.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Tugas")
                .setMessage("Yakin ingin menghapus '${tugas.namaTugas}'?")
                .setPositiveButton("Hapus") { _, _ ->
                    FirebaseUtil.db.collection("tugas").document(tugas.id)
                        .delete()
                        .addOnSuccessListener {
                            Toast.makeText(context, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount() = list.size
}