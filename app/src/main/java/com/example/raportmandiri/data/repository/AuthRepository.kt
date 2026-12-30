package com.example.raportmandiri.data.repository

import com.example.raportmandiri.data.remote.KelasDto
import kotlinx.coroutines.delay

enum class AccountType(val label: String, val idLabel: String) {
    SISWA("Siswa", "NIS"),
    GURU("Guru", "NIP")
}

data class AuthUser(val id: Int, val name: String, val role: String)

/** Error dari server; fieldErrors = pesan per kolom (kunci: nama, nip, nis, email, password, kelasId). */
class ApiException(
    message: String,
    val fieldErrors: Map<String, String> = emptyMap()
) : Exception(message)

interface AuthRepository {
    suspend fun login(type: AccountType, email: String, password: String): Result<AuthUser>
    suspend fun getKelas(): Result<List<KelasDto>>
    suspend fun register(
        type: AccountType,
        name: String,
        identityNumber: String,
        email: String,
        password: String,
        kelasId: Int? = null,
        kodeSekolah: String? = null
    ): Result<Unit>
}

class FakeAuthRepository : AuthRepository {
    override suspend fun login(type: AccountType, email: String, password: String): Result<AuthUser> {
        delay(800)
        return if (email == "admin@sekolah.id" && password == "password1")
            Result.success(AuthUser(1, "Admin Sekolah", "admin"))
        else Result.failure(Exception("Email atau password salah"))
    }

    override suspend fun getKelas(): Result<List<KelasDto>> =
        Result.success(listOf(KelasDto(1, "X IPA 1", "2026/2027")))

    override suspend fun register(
        type: AccountType,
        name: String,
        identityNumber: String,
        email: String,
        password: String,
        kelasId: Int?,
        kodeSekolah: String?
    ): Result<Unit> {
        delay(800)
        return Result.success(Unit)
    }
}