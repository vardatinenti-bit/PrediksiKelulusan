package com.example.prediksikelulusan

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.JsonObject
import com.google.gson.JsonElement
import com.google.gson.JsonNull
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var btnMuat: Button
    private lateinit var tvStatus: TextView
    private lateinit var adapter: DataAdapter

    private var halaman = 1
    private val limit = 10
    private var sedangMemuat = false

    private val semuaData = mutableListOf<DataModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Menghubungkan komponen XML
        recyclerView = findViewById(R.id.recyclerView)
        btnMuat = findViewById(R.id.btnMuat)
        tvStatus = findViewById(R.id.tvStatus)

        // Membuat adapter dan menangani klik data mahasiswa
        adapter = DataAdapter { data ->
            val intent = Intent(this, ResultActivity::class.java)

            intent.putExtra("nim", data.nim)
            intent.putExtra("ipk", data.ipk)
            intent.putExtra("jumlah_sks", data.jumlah_sks)
            intent.putExtra("kehadiran", data.kehadiran)
            intent.putExtra("nilai_rata_rata", data.nilai_rata_rata)
            intent.putExtra("jumlah_semester", data.jumlah_semester)
            intent.putExtra("status_kelulusan", data.status_kelulusan)

            startActivity(intent)
        }

        recyclerView.adapter = adapter

        // Mengambil data pertama kali
        muatData()

        // Tombol untuk mengambil halaman berikutnya
        btnMuat.setOnClickListener {
            muatData()
        }
    }

    private fun muatData() {

        if (sedangMemuat) return

        sedangMemuat = true
        btnMuat.isEnabled = false

        tvStatus.text = "Sedang mengambil data mahasiswa..."

        lifecycleScope.launch {
            try {

                // Mengambil data dari API
                val response = RetrofitClient.api.ambilData(
                    halaman,
                    limit
                )

                // Memeriksa status response
                val status = response.get("status")
                    ?.asString

                if (status == "error") {
                    val pesan = response.get("message")?.asString
                        ?: "Terjadi kesalahan pada server"

                    throw Exception(pesan)
                }

                // Mengubah JSON menjadi daftar mahasiswa
                val dataBaru = parseData(response)

                // Filter data baru agar tidak ada NIM yang duplikat
                val dataUnikBaru = dataBaru.filter { baru ->
                    semuaData.none { it.nim == baru.nim }
                }

                if (dataUnikBaru.isEmpty()) {

                    tvStatus.text = if (semuaData.isEmpty()) {
                        "Data mahasiswa tidak ditemukan."
                    } else {
                        "Semua data mahasiswa sudah ditampilkan."
                    }

                    btnMuat.isEnabled = false

                } else {

                    // Menambahkan data baru ke daftar
                    semuaData.addAll(dataUnikBaru)

                    // Memperbarui RecyclerView
                    adapter.setData(semuaData.toList())

                    tvStatus.text =
                        "Berhasil memuat ${semuaData.size} data mahasiswa."

                    halaman++
                    btnMuat.isEnabled = true
                }

            } catch (e: Exception) {

                tvStatus.text = "Gagal mengambil data: ${e.message}"

                btnMuat.isEnabled = true

            } finally {

                sedangMemuat = false

            }
        }
    }
}

// Fungsi untuk membaca data JSON mahasiswa
private fun parseData(response: JsonObject): List<DataModel> {

    val hasil = mutableListOf<DataModel>()

    // Mengambil array data dari response JSON
    val dataArray = response.getAsJsonArray("data")
        ?: return hasil

    for (element in dataArray) {

        if (!element.isJsonObject) continue

        val obj = element.asJsonObject

        // Mengambil nilai berdasarkan beberapa kemungkinan nama kolom
        fun ambilNilai(vararg namaKolom: String): JsonElement? {

            for (nama in namaKolom) {
                val nilai = obj.get(nama)

                if (nilai != null && nilai !is JsonNull) {
                    return nilai
                }
            }

            return null
        }

        fun ambilString(vararg namaKolom: String): String {
            return try {
                ambilNilai(*namaKolom)?.asString ?: ""
            } catch (e: Exception) {
                ""
            }
        }

        fun ambilDouble(vararg namaKolom: String): Double {
            return try {
                ambilNilai(*namaKolom)?.asString
                    ?.replace(",", ".")
                    ?.toDoubleOrNull() ?: 0.0
            } catch (e: Exception) {
                0.0
            }
        }

        fun ambilInt(vararg namaKolom: String): Int {
            return try {
                ambilNilai(*namaKolom)?.asString
                    ?.toDoubleOrNull()
                    ?.toInt() ?: 0
            } catch (e: Exception) {
                0
            }
        }

        // Membuat objek DataModel
        val mahasiswa = DataModel(

            nim = ambilString(
                "nim",
                "NIM"
            ),

            ipk = ambilDouble(
                "ipk",
                "IPK"
            ),

            jumlah_sks = ambilInt(
                "jumlah_sks",
                "Jumlah SKS"
            ),

            kehadiran = ambilDouble(
                "kehadiran",
                "Kehadiran",
                "Kehadiran (%)"
            ),

            nilai_rata_rata = ambilDouble(
                "nilai_rata_rata",
                "Nilai Rata-rata"
            ),

            jumlah_semester = ambilInt(
                "jumlah_semester",
                "Jumlah Semester"
            ),

            status_kelulusan = ambilString(
                "status_kelulusan",
                "Status Kelulusan"
            )
        )

        hasil.add(mahasiswa)
    }

    return hasil
}
