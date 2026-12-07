package com.example.raportmandiri.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class RegisterRequest(
    val role: String,            // "guru" / "siswa" (huruf kecil)
    val nip: String? = null,     // hanya guru
    val nis: String? = null,     // hanya siswa
    val kelasId: Int? = null,    // hanya siswa
    val nama: String, val email: String, val password: String
)
data class ApiResponse<T>(val success: Boolean, val message: String?, val data: T?)
data class FieldError(val field: String, val message: String)
data class ApiError(val message: String?, val errors: List<FieldError>?)
data class KelasDto(val id: Int, val nama: String, val tahunAjaran: String)

// ApiService.kt
interface ApiService {
    @GET("auth/kelas") suspend fun getKelas(): ApiResponse<List<KelasDto>>
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): ApiResponse<Any>
}

// RetrofitClient.kt
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"   // emulator -> PC
    val api: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .build()
        Retrofit.Builder().baseUrl(BASE_URL).client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(ApiService::class.java)
    }
}