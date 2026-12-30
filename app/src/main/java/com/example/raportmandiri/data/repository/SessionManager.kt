package com.example.raportmandiri.data.repository

import com.example.raportmandiri.data.local.TokenStore
import com.example.raportmandiri.data.remote.RefreshRequest
import com.example.raportmandiri.data.remote.RetrofitClient

object SessionManager {
    @Volatile private var lastTouch = 0L

    fun touch() { lastTouch = System.currentTimeMillis() }

    suspend fun saveActivity() {
        if (lastTouch > 0) TokenStore.update { it.copy(lastActive = maxOf(it.lastActive, lastTouch)) }
    }

    suspend fun logoutIfIdle() {
        val s = TokenStore.current() ?: return
        val idle = System.currentTimeMillis() - maxOf(s.lastActive, lastTouch)
        if (idle > s.idleMinutes * 60_000L) logout()
    }

    /** Sesi lokal tetap dihapus walaupun server tidak bisa dihubungi. */
    suspend fun logout() {
        val s = TokenStore.current() ?: return
        runCatching { RetrofitClient.api.logout(RefreshRequest(s.refreshToken)) }
        TokenStore.clear()
    }
}
