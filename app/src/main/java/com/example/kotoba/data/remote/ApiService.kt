package com.example.kotoba.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit API interface for remote data source.
 */
interface ApiService {

    @GET("words/{kanji}")
    suspend fun getWordsForKanji(@Path("kanji") kanji: String): List<KanjiWordDto>

    companion object {
        private const val BASE_URL = "https://kanjiapi.dev/v1/"

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
