package com.TugasAkhir.pmobile.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.TugasAkhir.pmobile.adapter.TugasSimpleAdapter
import com.TugasAkhir.pmobile.databinding.PageTugasTerdekatBinding
import com.TugasAkhir.pmobile.model.Tugas
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class TugasTerdekatFragment : Fragment() {

    private var _binding: PageTugasTerdekatBinding? = null
    private val binding get() = _binding!!
    private val tugasList = arrayListOf<Tugas>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PageTugasTerdekatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvTugas.layoutManager = LinearLayoutManager(requireContext())
        loadTugasTerdekat()
    }

    private fun loadTugasTerdekat() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseUtil.db.collection("tugas")
            .whereEqualTo("userId", uid)
            .whereEqualTo("selesai", false)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Log.e("TugasFragment", "Error: ${error.message}")
                    return@addSnapshotListener
                }

                tugasList.clear()

                value?.forEach { doc ->
                    val tugas = doc.toObject(Tugas::class.java)
                    tugas.id = doc.id
                    tugasList.add(tugas)
                }

                // Sortir berdasarkan deadline terdekat
                tugasList.sortBy { parseDeadline(it.deadline) }

                if (tugasList.isEmpty()) {
                    binding.rvTugas.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvTugas.visibility = View.VISIBLE
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvTugas.adapter = TugasSimpleAdapter(tugasList)
                }
            }
    }

    private fun parseDeadline(deadline: String): Date {
        return try {
            val format = SimpleDateFormat("EEEE, dd MMM yyyy - HH:mm", Locale("id", "ID"))
            format.parse(deadline.replace(" WIB", "")) ?: Date()
        } catch (e: Exception) {
            Date()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}