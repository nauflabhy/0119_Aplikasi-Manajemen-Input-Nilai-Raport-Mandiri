package com.example.raportmandiri.data.remote

data class RegisterRequest(
    val role: String,          // "guru" atau "siswa" (huruf kecil)
    val nip: String? = null,   // hanya guru
    val nis: String? = null,   // hanya siswa
    val kelasId: Int? = null,  // hanya siswa
    val nama: String,
    val email: String,
    val password: String,
    val kodeSekolah: String? = null // hanya guru
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String?,
    val data: T?
)

data class FieldError(val field: String, val message: String)

data class ApiError(
    val message: String?,
    val errors: List<FieldError>?
)

data class KelasDto(
    val id: Int,
    val nama: String,
    val tahunAjaran: String
)

data class LoginRequest(
    val email: String,
    val password: String,
    val role: String
)

data class LoginData(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val sessionIdleTimeoutMinutes: Int
)

data class UserDto(
    val id: Int,
    val role: String,       // "guru" atau "siswa"
    val email: String,
    val nama: String,
    val nip: String? = null,
    val nis: String? = null,
    val kelas: KelasDto? = null
)

data class RefreshRequest(val refreshToken: String)

data class TokenData(val accessToken: String, val refreshToken: String)

data class SiswaDto(val id: Int, val nis: String, val nama: String, val email: String? = null)

data class UbahSiswaRequest(val nis: String, val nama: String, val kelasId: Int)


data class MasterDto(
    val id: Int,
    val nama: String? = null,
    val jenis: String? = null,
    val tahunAjaran: String? = null,
    val aktif: Boolean? = null,
    val jumlahSiswa: Int? = null
)

data class MasterRequest(
    val nama: String? = null,
    val jenis: String? = null,
    val tahunAjaran: String? = null,
    val aktif: Boolean? = null
)

data class AturMapelRequest(val semesterId: Int, val mapelIds: List<Int>)
