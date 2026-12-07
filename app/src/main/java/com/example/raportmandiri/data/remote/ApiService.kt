package com.example.raportmandiri.data.remote

import com.example.raportmandiri.data.remote.ApiResponse
import com.example.raportmandiri.data.remote.KelasDto
import com.example.raportmandiri.data.remote.RegisterRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("auth/kelas")
    suspend fun getKelas(): ApiResponse<List<KelasDto>>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<Any>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>
}