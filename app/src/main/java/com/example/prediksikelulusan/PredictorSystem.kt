package com.example.prediksikelulusan

import android.content.Context
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class PredictorSystem(context: Context) {

    private var interpreter: Interpreter? = null

    init {
        try {
            val model = loadModelFile(
                context,
                "model_status_kelulusan.tflite"
            )

            val options = Interpreter.Options()
            interpreter = Interpreter(model, options)

            Log.d("PredictorSystem", "Model berhasil dimuat")

        } catch (e: Exception) {
            Log.e("PredictorSystem", "Gagal memuat model", e)
        }
    }

    // Memuat model dari folder assets
    private fun loadModelFile(
        context: Context,
        modelName: String
    ): MappedByteBuffer {

        val fileDescriptor = context.assets.openFd(modelName)

        FileInputStream(fileDescriptor.fileDescriptor).use { inputStream ->

            val fileChannel = inputStream.channel

            return fileChannel.map(
                FileChannel.MapMode.READ_ONLY,
                fileDescriptor.startOffset,
                fileDescriptor.declaredLength
            )
        }
    }

    // Normalisasi Min-Max
    private fun normalisasi(
        nilai: Float,
        min: Float,
        max: Float
    ): Float {

        if (max <= min) {
            throw IllegalArgumentException(
                "Nilai maksimum harus lebih besar dari minimum"
            )
        }

        return (nilai - min) / (max - min)
    }

    // Normalisasi 5 fitur mahasiswa
    private fun normalisasiFitur(
        ipk: Float,
        jumlahSks: Float,
        kehadiran: Float,
        nilaiRataRata: Float,
        jumlahSemester: Float
    ): FloatArray {

        return floatArrayOf(

            normalisasi(ipk, 0f, 4f),

            normalisasi(jumlahSks, 0f, 144f),

            normalisasi(kehadiran, 0f, 100f),

            normalisasi(nilaiRataRata, 0f, 100f),

            normalisasi(jumlahSemester, 0f, 14f)

        )
    }

    // Melakukan prediksi status kelulusan
    fun getPrediction(
        ipk: Float,
        jumlahSks: Float,
        kehadiran: Float,
        nilaiRataRata: Float,
        jumlahSemester: Float
    ): String {

        val currentInterpreter = interpreter ?: return "Model tidak tersedia"

        return try {

            // Validasi nilai input
            if (
                ipk !in 0f..4f ||
                jumlahSks !in 0f..144f ||
                kehadiran !in 0f..100f ||
                nilaiRataRata !in 0f..100f ||
                jumlahSemester !in 0f..14f
            ) {
                throw IllegalArgumentException(
                    "Nilai fitur mahasiswa di luar rentang"
                )
            }

            // Normalisasi input
            val fitur = normalisasiFitur(
                ipk,
                jumlahSks,
                kehadiran,
                nilaiRataRata,
                jumlahSemester
            )

            // Memeriksa jumlah fitur model
            val inputShape =
                currentInterpreter.getInputTensor(0).shape()

            val expectedFeatures = inputShape.last()

            require(expectedFeatures == fitur.size) {
                "Model membutuhkan $expectedFeatures fitur, " +
                        "tetapi tersedia ${fitur.size} fitur"
            }

            // Menyiapkan input
            val input = arrayOf(fitur)

            // Menyiapkan output
            val outputShape =
                currentInterpreter.getOutputTensor(0).shape()

            val outputSize = outputShape.last()

            val output = Array(1) {
                FloatArray(outputSize)
            }

            // Menjalankan model
            currentInterpreter.run(input, output)

            val hasil = output[0]

            Log.d(
                "PredictorSystem",
                "Hasil prediksi: ${hasil.contentToString()}"
            )

            // Mengubah hasil menjadi status kelulusan
            when {
                hasil.size == 1 -> {
                    if (hasil[0] >= 0.5f) {
                        "Lulus"
                    } else {
                        "Tidak Lulus"
                    }
                }

                hasil.size == 2 -> {
                    if (hasil[1] > hasil[0]) {
                        "Lulus"
                    } else {
                        "Tidak Lulus"
                    }
                }

                else -> {
                    "Format output model tidak sesuai"
                }
            }

        } catch (e: Exception) {

            Log.e(
                "PredictorSystem",
                "Gagal melakukan prediksi",
                e
            )

            "Prediksi gagal"
        }
    }

    // Menutup interpreter
    fun close() {
        try {
            interpreter?.close()
            interpreter = null

            Log.d(
                "PredictorSystem",
                "Interpreter berhasil ditutup"
            )

        } catch (e: Exception) {
            Log.e(
                "PredictorSystem",
                "Gagal menutup interpreter",
                e
            )
        }
    }
}
