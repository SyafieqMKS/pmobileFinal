package com.TugasAkhir.pmobile.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.TugasAkhir.pmobile.adapter.JadwalSimpleAdapter
import com.TugasAkhir.pmobile.databinding.PageJadwalHariIniBinding
import com.TugasAkhir.pmobile.model.Jadwal
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class JadwalHariIniFragment : Fragment() {

    private var _binding: PageJadwalHariIniBinding? = null
    private val binding get() = _binding!!
    private val jadwalList = arrayListOf<Jadwal>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PageJadwalHariIniBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvJadwal.layoutManager = LinearLayoutManager(requireContext())
        loadJadwalHariIni()
    }

    private fun loadJadwalHariIni() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        // Dapatkan hari ini
        val calendar = Calendar.getInstance()
        val hariIni = SimpleDateFormat("EEEE", Locale("id", "ID")).format(calendar.time)

        Log.d("JadwalFragment", "Hari ini: $hariIni")

        FirebaseUtil.db.collection("jadwal")
            .whereEqualTo("userId", uid)
            .whereEqualTo("hari", hariIni)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("JadwalFragment", "Error: ${error.message}")
                    return@addSnapshotListener
                }

                jadwalList.clear()

                value?.forEach { doc ->
                    val jadwal = doc.toObject(Jadwal::class.java)
                    jadwal.id = doc.id
                    jadwalList.add(jadwal)
                }

                // Sortir berdasarkan jam mulai
                jadwalList.sortBy { it.jamMulai }

                if (jadwalList.isEmpty()) {
                    binding.rvJadwal.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvJadwal.visibility = View.VISIBLE
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvJadwal.adapter = JadwalSimpleAdapter(jadwalList)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}