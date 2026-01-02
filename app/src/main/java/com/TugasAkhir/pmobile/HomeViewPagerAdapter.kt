package com.TugasAkhir.pmobile.adapter

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.TugasAkhir.pmobile.fragment.JadwalHariIniFragment
import com.TugasAkhir.pmobile.fragment.TugasTerdekatFragment

class HomeViewPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TugasTerdekatFragment()
            1 -> JadwalHariIniFragment()
            else -> TugasTerdekatFragment()
        }
    }
}