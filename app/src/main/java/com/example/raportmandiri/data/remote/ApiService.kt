package com.example.raportmandiri.data.remote

import com.example.raportmandiri.data.remote.ApiResponse
import com.example.raportmandiri.data.remote.KelasDto
import com.example.raportmandiri.data.remote.RegisterRequest
import com.example.raportmandiri.data.remote.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // Daftar siswa (Guru). Cocokkan dua path ini dengan routes di backend.
    @GET("kelas")
    suspend fun getDaftarKelas(): ApiResponse<List<KelasDto>>

    @POST("siswa")
    suspend fun tambahSiswa(@Body body: RegisterRequest): ApiResponse<Any>

    @retrofit2.http.PUT("siswa/{id}")
    suspend fun ubahSiswa(@Path("id") id: Int, @Body body: UbahSiswaRequest): ApiResponse<Any>

    @retrofit2.http.DELETE("siswa/{id}")
    suspend fun hapusSiswa(@Path("id") id: Int): ApiResponse<Any>

    // Persetujuan akun siswa (Guru)
    @GET("siswa/pending")
    suspend fun getPendaftar(): ApiResponse<List<PendaftarDto>>

    @POST("siswa/{id}/setujui")
    suspend fun setujuiSiswa(@Path("id") id: Int): ApiResponse<Any>

    @retrofit2.http.DELETE("siswa/{id}/tolak")
    suspend fun tolakSiswa(@Path("id") id: Int): ApiResponse<Any>

    // Nilai raport (Siswa)
    @GET("raport/saya")
    suspend fun getRaport(@Query("kelasId") kelasId: Int, @Query("semesterId") semesterId: Int): ApiResponse<RaportData>

    @GET("raport/saya/cetak")
    suspend fun getCetakRaport(@Query("kelasId") kelasId: Int, @Query("semesterId") semesterId: Int): ApiResponse<RaportData>

    // Input nilai (Guru)
    @GET("siswa/{siswaId}/mapel")
    suspend fun getMapelSiswa(@Path("siswaId") siswaId: Int, @Query("kelasId") kelasId: Int, @Query("semesterId") semesterId: Int): ApiResponse<MapelSiswaData>

    @GET("nilai/form/{siswaId}/{mapelId}")
    suspend fun getNilaiForm(@Path("siswaId") siswaId: Int, @Path("mapelId") mapelId: Int, @Query("kelasId") kelasId: Int, @Query("semesterId") semesterId: Int): ApiResponse<NilaiFormData>

    @POST("nilai/hitung")
    suspend fun hitungNilai(@Body body: HitungRequest): ApiResponse<HitungData>

    @POST("nilai")
    suspend fun createNilai(@Body body: NilaiRequest): ApiResponse<Any>

    @retrofit2.http.PUT("nilai/{id}")
    suspend fun updateNilai(@Path("id") id: Int, @Body body: NilaiRequest): ApiResponse<Any>

    @retrofit2.http.DELETE("nilai/{id}")
    suspend fun deleteNilai(@Path("id") id: Int): ApiResponse<Any>

    // Data Master (Guru): res = semester | kelas | mapel
    @GET("{res}")
    suspend fun getMaster(@Path("res") res: String, @Query("search") search: String?): ApiResponse<List<MasterDto>>

    @POST("{res}")
    suspend fun addMaster(@Path("res") res: String, @Body body: MasterRequest): ApiResponse<Any>

    @retrofit2.http.PUT("{res}/{id}")
    suspend fun editMaster(@Path("res") res: String, @Path("id") id: Int, @Body body: MasterRequest): ApiResponse<Any>

    @retrofit2.http.DELETE("{res}/{id}")
    suspend fun deleteMaster(@Path("res") res: String, @Path("id") id: Int): ApiResponse<Any>

    @GET("kelas/{kelasId}/mapel")
    suspend fun getMapelKelas(@Path("kelasId") kelasId: Int, @Query("semesterId") semesterId: Int): ApiResponse<List<Int>>

    @retrofit2.http.PUT("kelas/{kelasId}/mapel")
    suspend fun setMapelKelas(@Path("kelasId") kelasId: Int, @Body body: AturMapelRequest): ApiResponse<Any>

    @GET("semester")
    suspend fun getSemester(): ApiResponse<List<com.google.gson.JsonObject>>

    @GET("kelas/{kelasId}/siswa")
    suspend fun getSiswa(
        @Path("kelasId") kelasId: Int,
        @Query("semesterId") semesterId: Int,
        @Query("search") search: String?
    ): ApiResponse<com.google.gson.JsonElement>

    @GET("auth/kelas")
    suspend fun getKelas(): ApiResponse<List<KelasDto>>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<Any>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): ApiResponse<TokenData>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiResponse<Any>
}