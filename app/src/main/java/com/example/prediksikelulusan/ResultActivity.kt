package com.example.prediksikelulusan

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    private lateinit var tvNim: TextView
    private lateinit var tvIpk: TextView
    private lateinit var tvJumlahSks: TextView
    private lateinit var tvKehadiran: TextView
    private lateinit var tvNilaiRataRata: TextView
    private lateinit var tvJumlahSemester: TextView
    private lateinit var tvStatusKelulusan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        // Menghubungkan TextView dengan XML
        tvNim = findViewById(R.id.tvNim)
        tvIpk = findViewById(R.id.tvIpk)
        tvJumlahSks = findViewById(R.id.tvJumlahSks)
        tvKehadiran = findViewById(R.id.tvKehadiran)
        tvNilaiRataRata = findViewById(R.id.tvNilaiRataRata)
        tvJumlahSemester = findViewById(R.id.tvJumlahSemester)
        tvStatusKelulusan = findViewById(R.id.tvStatusKelulusan)

        // Menerima data dari MainActivity
        val nim = intent.getStringExtra("nim") ?: "-"
        val ipk = intent.getDoubleExtra("ipk", 0.0)
        val jumlahSks = intent.getIntExtra("jumlah_sks", 0)
        val kehadiran = intent.getDoubleExtra("kehadiran", 0.0)
        val nilaiRataRata = intent.getDoubleExtra("nilai_rata_rata", 0.0)
        val jumlahSemester = intent.getIntExtra("jumlah_semester", 0)
        val statusKelulusan =
            intent.getStringExtra("status_kelulusan") ?: "-"

        // Menampilkan data mahasiswa
        tvNim.text = nim
        tvIpk.text = ipk.toString()
        tvJumlahSks.text = jumlahSks.toString()
        tvKehadiran.text = "$kehadiran%"
        tvNilaiRataRata.text = nilaiRataRata.toString()
        tvJumlahSemester.text = jumlahSemester.toString()
        tvStatusKelulusan.text = statusKelulusan
    }
}
