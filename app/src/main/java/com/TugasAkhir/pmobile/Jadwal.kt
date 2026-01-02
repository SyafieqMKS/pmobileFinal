package com.TugasAkhir.pmobile.model

data class Jadwal(
    var id: String = "",
    val userId: String = "",  // ← TAMBAHKAN INI
    val mataKuliah: String = "",
    val hari: String = "",
    val jamMulai: String = "",
    val jamSelesai: String = "",
    val ruangan: String = ""
)