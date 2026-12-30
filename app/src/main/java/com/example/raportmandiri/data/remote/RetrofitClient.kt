package com.example.raportmandiri.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Emulator Android -> komputer: 10.0.2.2
    // HP fisik: ganti dengan IP LAN laptop, mis. "http://192.168.1.10:3000/api/v1/"
    // Wajib berakhiran "/"
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    val api: ApiService by lazy {
        // BASIC saja: level BODY akan mencetak password ke Logcat
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(create(OkHttpClient.Builder().build())))
            .build()

        create(client)
    }

    private fun create(client: OkHttpClient): ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}