package com.TugasAkhir.pmobile.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.TugasAkhir.pmobile.R
import com.TugasAkhir.pmobile.activity.EditTugasActivity
import com.TugasAkhir.pmobile.databinding.ItemTugasBinding
import com.TugasAkhir.pmobile.model.Tugas
import com.TugasAkhir.pmobile.utils.FirebaseUtil

class TugasAdapter(
    private val list: List<Tugas>,
    private val context: Context
) : RecyclerView.Adapter<TugasAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTugasBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTugasBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tugas = list[position]

        holder.binding.tvNamaTugas.text = tugas.namaTugas
        holder.binding.tvDeadline.text = tugas.deadline
        holder.binding.checkboxSelesai.isChecked = false // Selalu false untuk tugas aktif

        // Background putih untuk tugas aktif
        holder.binding.cardContainer.setBackgroundColor(
            ContextCompat.getColor(context, R.color.card)
        )

        // Checkbox listener - Tampilkan dialog konfirmasi
        holder.binding.checkboxSelesai.setOnClickListener {
            // Batalkan checked otomatis
            holder.binding.checkboxSelesai.isChecked = false

            // Tampilkan dialog konfirmasi
            showConfirmationDialog(tugas)
        }

        // Prevent checkbox dari di-check langsung saat diklik
        holder.binding.checkboxSelesai.setOnCheckedChangeListener(null)

        // Button Edit - selalu enabled untuk tugas aktif
        holder.binding.btnEdit.setOnClickListener {
            val intent = Intent(context, EditTugasActivity::class.java).apply {
                putExtra("TUGAS_ID", tugas.id)
                putExtra("NAMA_TUGAS", tugas.namaTugas)
                putExtra("DEADLINE", tugas.deadline)
                putExtra("DESKRIPSI", tugas.deskripsi)
            }
            context.startActivity(intent)
        }

        // Button Hapus
        holder.binding.btnHapus.setOnClickListener {
            showDeleteDialog(tugas)
        }
    }

    override fun getItemCount() = list.size

    // Dialog konfirmasi untuk menandai tugas selesai
    private fun showConfirmationDialog(tugas: Tugas) {
        AlertDialog.Builder(context)
            .setTitle("Selesaikan Tugas")
            .setMessage("Tandai tugas '${tugas.namaTugas}' sebagai selesai?")
            .setPositiveButton("Selesai") { dialog, _ ->
                // Tandai sebagai selesai
                FirebaseUtil.db.collection("tugas").document(tugas.id)
                    .update("selesai", true)
                    .addOnSuccessListener {
                        Toast.makeText(
                            context,
                            "Tugas selesai! Pindah ke Tugas Selesai",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "Gagal memperbarui tugas",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                // Tidak melakukan apa-apa
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    // Dialog konfirmasi untuk menghapus tugas
    private fun showDeleteDialog(tugas: Tugas) {
        AlertDialog.Builder(context)
            .setTitle("Hapus Tugas")
            .setMessage("Yakin ingin menghapus '${tugas.namaTugas}'?")
            .setPositiveButton("Hapus") { dialog, _ ->
                FirebaseUtil.db.collection("tugas").document(tugas.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Tugas dihapus", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Gagal menghapus tugas", Toast.LENGTH_SHORT).show()
                    }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }
}