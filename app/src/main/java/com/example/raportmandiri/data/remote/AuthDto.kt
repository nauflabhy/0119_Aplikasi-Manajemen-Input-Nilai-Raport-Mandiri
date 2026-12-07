package com.example.raportmandiri.data.remote

data class RegisterRequest(
    val role: String,          // "guru" atau "siswa" (huruf kecil)
    val nip: String? = null,   // hanya guru
    val nis: String? = null,   // hanya siswa
    val kelasId: Int? = null,  // hanya siswa
    val nama: String,
    val email: String,
    val password: String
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