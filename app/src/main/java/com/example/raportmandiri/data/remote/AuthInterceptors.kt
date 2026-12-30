package com.example.raportmandiri.data.remote

import com.example.raportmandiri.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.HttpException

private val PUBLIC = listOf("auth/login", "auth/register", "auth/kelas", "auth/refresh")

/** Menempelkan access token ke setiap request yang butuh login. */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (PUBLIC.any { request.url.encodedPath.endsWith(it) }) return chain.proceed(request)
        val token = runBlocking { TokenStore.current()?.accessToken } ?: return chain.proceed(request)
        return chain.proceed(request.withToken(token))
    }
}

/** Dipanggil OkHttp saat server menjawab 401: refresh sekali, lalu ulangi request. */
class TokenAuthenticator(private val refreshApi: ApiService) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        val sent = response.request.header("Authorization") ?: return null
        if (response.priorResponse != null) return null

        // synchronized: refresh token dirotasi, jadi tidak boleh dipakai dua kali
        synchronized(this) {
            return runBlocking {
                val session = TokenStore.current() ?: return@runBlocking null
                if (sent != "Bearer ${session.accessToken}") {
                    return@runBlocking response.request.withToken(session.accessToken)
                }
                try {
                    val data = refreshApi.refresh(RefreshRequest(session.refreshToken)).data
                        ?: return@runBlocking null
                    TokenStore.update {
                        it.copy(accessToken = data.accessToken, refreshToken = data.refreshToken)
                    }
                    response.request.withToken(data.accessToken)
                } catch (e: HttpException) {
                    if (e.code() == 401 || e.code() == 403) TokenStore.clear()
                    null
                } catch (e: java.io.IOException) {
                    null // jaringan putus: sesi dipertahankan
                }
            }
        }
    }
}

private fun Request.withToken(token: String) =
    newBuilder().header("Authorization", "Bearer $token").build()
