package com.TugasAkhir.pmobile.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.TugasAkhir.pmobile.PengaturanActivity
import com.TugasAkhir.pmobile.R
import com.TugasAkhir.pmobile.adapter.HomeViewPagerAdapter
import com.TugasAkhir.pmobile.databinding.ActivityMainBinding
import com.TugasAkhir.pmobile.utils.FirebaseUtil
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listenUserName()
        setupNavigation()
        setupViewPager()
    }

    private fun setupViewPager() {
        val adapter = HomeViewPagerAdapter(this)
        binding.viewPager.adapter = adapter

        // Listener untuk update tab indicator
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateTabIndicator(position)
            }
        })

        // Click tab untuk pindah page
        binding.tabTugas.setOnClickListener {
            binding.viewPager.currentItem = 0
        }

        binding.tabJadwal.setOnClickListener {
            binding.viewPager.currentItem = 1
        }
    }

    private fun updateTabIndicator(position: Int) {
        if (position == 0) {
            // Tugas Terdekat aktif
            binding.tabTugas.setTextColor(getColor(R.color.primary))
            binding.tabTugas.textSize = 16f
            binding.tabTugas.setTypeface(null, android.graphics.Typeface.BOLD)

            binding.tabJadwal.setTextColor(getColor(R.color.text_secondary))
            binding.tabJadwal.textSize = 16f
            binding.tabJadwal.setTypeface(null, android.graphics.Typeface.NORMAL)
        } else {
            // Jadwal Hari Ini aktif
            binding.tabJadwal.setTextColor(getColor(R.color.primary))
            binding.tabJadwal.textSize = 16f
            binding.tabJadwal.setTypeface(null, android.graphics.Typeface.BOLD)

            binding.tabTugas.setTextColor(getColor(R.color.text_secondary))
            binding.tabTugas.textSize = 16f
            binding.tabTugas.setTypeface(null, android.graphics.Typeface.NORMAL)
        }
    }

    private fun setupNavigation() {
        binding.btnTugas.setOnClickListener {
            startActivity(Intent(this, TugasActivity::class.java))
        }

        binding.btnJadwal.setOnClickListener {
            startActivity(Intent(this, JadwalActivity::class.java))
        }

        binding.btnTugasSelesai.setOnClickListener {
            startActivity(Intent(this, TugasSelesaiActivity::class.java))
        }

        binding.btnTambahJadwal.setOnClickListener {
            startActivity(Intent(this, TambahJadwalActivity::class.java))
        }

        binding.btnTambahTugas.setOnClickListener {
            startActivity(Intent(this, TambahTugasActivity::class.java))
        }

        binding.navHome.setOnClickListener {
            Log.d("MainActivity", "Already on Home")
        }

        binding.navPengaturan.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }
    }

    private fun listenUserName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            binding.tvNamaUser.text = "Nama Pengguna"
            return
        }

        FirebaseUtil.db.collection("users")
            .document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    binding.tvNamaUser.text = snapshot.getString("name") ?: "Nama Pengguna"
                }
            }
    }
}