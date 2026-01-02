package com.TugasAkhir.pmobile.adapter

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.TugasAkhir.pmobile.activity.EditJadwalActivity
import com.TugasAkhir.pmobile.databinding.ItemJadwalPengaturanBinding
import com.TugasAkhir.pmobile.model.Jadwal
import com.TugasAkhir.pmobile.utils.FirebaseUtil

class JadwalPengaturanAdapter(
    private val list: List<Jadwal>,
    private val context: Context
) : RecyclerView.Adapter<JadwalPengaturanAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemJadwalPengaturanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJadwalPengaturanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val jadwal = list[position]

        holder.binding.tvMatkul.text = jadwal.mataKuliah
        holder.binding.tvHari.text = jadwal.hari
        holder.binding.tvJam.text = "${jadwal.jamMulai} - ${jadwal.jamSelesai}"
        holder.binding.tvRuangan.text = "Ruangan: ${jadwal.ruangan}"

        // Button Edit
        holder.binding.btnEdit.setOnClickListener {
            val intent = Intent(context, EditJadwalActivity::class.java).apply {
                putExtra("JADWAL_ID", jadwal.id)
                putExtra("MATA_KULIAH", jadwal.mataKuliah)
                putExtra("HARI", jadwal.hari)
                putExtra("JAM_MULAI", jadwal.jamMulai)
                putExtra("JAM_SELESAI", jadwal.jamSelesai)
                putExtra("RUANGAN", jadwal.ruangan)
            }
            context.startActivity(intent)
        }

        // Button Hapus
        holder.binding.btnHapus.setOnClickListener {
            AlertDialog.Builder(context)
                .setTitle("Hapus Jadwal")
                .setMessage("Yakin ingin menghapus jadwal '${jadwal.mataKuliah}'?")
                .setPositiveButton("Hapus") { _, _ ->
                    FirebaseUtil.db.collection("jadwal").document(jadwal.id)
                        .delete()
                        .addOnSuccessListener {
                            Toast.makeText(context, "Jadwal dihapus", Toast.LENGTH_SHORT).show()
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Gagal menghapus jadwal", Toast.LENGTH_SHORT).show()
                        }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount() = list.size
}