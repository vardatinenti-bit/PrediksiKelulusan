package com.example.prediksikelulusan

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Logging untuk melihat request dan response API
    private val log = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Konfigurasi OkHttpClient
    private val client = OkHttpClient.Builder()
        .addInterceptor(log)
        .build()

    // Konfigurasi Retrofit
    val api: ApiService = Retrofit.Builder()
        .baseUrl(
            "https://script.google.com/macros/s/AKfycbyQppHclddo_URSGt8qtj8DRLBwVXpu_k1xvhpZSGh6BUxgaRN59yWpYFdIcYs8lg/"
        )
        .client(client)
        .addConverterFactory(
            GsonConverterFactory.create()
        )
        .build()
        .create(ApiService::class.java)
}
