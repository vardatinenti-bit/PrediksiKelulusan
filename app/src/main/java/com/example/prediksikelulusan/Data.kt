package com.example.prediksikelulusan

data class DataModel(
    val nim: String,
    val ipk: Double,
    val jumlah_sks: Int,
    val kehadiran: Double,
    val nilai_rata_rata: Double,
    val jumlah_semester: Int,
    val status_kelulusan: String
)
