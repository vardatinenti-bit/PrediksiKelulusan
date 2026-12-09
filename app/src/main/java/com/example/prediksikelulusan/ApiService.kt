package com.example.prediksikelulusan

import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("exec")
    suspend fun ambilData(
        @Query("page") halaman: Int,
        @Query("limit") limit: Int,
        @Query("_page") _halaman: Int = halaman,
        @Query("_limit") _limit: Int = limit
    ): JsonObject
}
