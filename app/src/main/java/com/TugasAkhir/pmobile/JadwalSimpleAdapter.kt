package com.TugasAkhir.pmobile.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.TugasAkhir.pmobile.databinding.ItemJadwalSimpleBinding
import com.TugasAkhir.pmobile.model.Jadwal

class JadwalSimpleAdapter(private val list: List<Jadwal>) :
    RecyclerView.Adapter<JadwalSimpleAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemJadwalSimpleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemJadwalSimpleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val jadwal = list[position]
        holder.binding.tvMatkul.text = jadwal.mataKuliah
        holder.binding.tvJam.text = "${jadwal.jamMulai} - ${jadwal.jamSelesai}"
        holder.binding.tvRuangan.text = "Ruangan: ${jadwal.ruangan}"
    }

    override fun getItemCount() = list.size
}