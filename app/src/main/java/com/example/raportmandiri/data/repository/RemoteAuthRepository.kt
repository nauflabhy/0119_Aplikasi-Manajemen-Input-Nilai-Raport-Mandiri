package com.example.raportmandiri.data.repository

import com.example.raportmandiri.data.local.Session
import com.example.raportmandiri.data.local.TokenStore
import com.example.raportmandiri.data.remote.ApiError
import com.example.raportmandiri.data.remote.ApiService
import com.example.raportmandiri.data.remote.KelasDto
import com.example.raportmandiri.data.remote.LoginRequest
import com.example.raportmandiri.data.remote.RegisterRequest
import com.example.raportmandiri.data.remote.RetrofitClient
import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

class RemoteAuthRepository(
    private val api: ApiService = RetrofitClient.api
) : AuthRepository {

    override suspend fun login(type: AccountType, email: String, password: String): Result<AuthUser> =
        safeCall {
            val data = api.login(LoginRequest(email, password, type.name.lowercase())).data
                ?: throw IOException("Respons server kosong")
            TokenStore.save(
                Session(
                    data.accessToken, data.refreshToken, data.user.nama, data.user.role,
                    data.sessionIdleTimeoutMinutes, System.currentTimeMillis()
                )
            )
            SessionManager.touch()
            AuthUser(id = data.user.id, name = data.user.nama, role = data.user.role)
        }

    override suspend fun getKelas(): Result<List<KelasDto>> =
        safeCall { api.getKelas().data.orEmpty() }

    override suspend fun register(
        type: AccountType,
        name: String,
        identityNumber: String,
        email: String,
        password: String,
        kelasId: Int?,
        kodeSekolah: String?
    ): Result<Unit> = safeCall {
        api.register(
            RegisterRequest(
                role = type.name.lowercase(),
                nip = identityNumber.takeIf { type == AccountType.GURU },
                nis = identityNumber.takeIf { type == AccountType.SISWA },
                kelasId = kelasId.takeIf { type == AccountType.SISWA },
                nama = name,
                email = email,
                password = password,
                kodeSekolah = kodeSekolah.takeIf { type == AccountType.GURU }
            )
        )
        Unit
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: HttpException) {
        val body = e.response()?.errorBody()?.string()
        val apiError = runCatching { Gson().fromJson(body, ApiError::class.java) }.getOrNull()
        Result.failure(
            ApiException(
                message = apiError?.message ?: "Terjadi kesalahan (${e.code()})",
                fieldErrors = apiError?.errors?.associate { it.field to it.message }.orEmpty()
            )
        )
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi Anda."))
    }
}