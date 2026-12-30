package com.example.raportmandiri.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val name: String,
    val role: String,
    val idleMinutes: Int,
    val lastActive: Long
)

private val Context.dataStore by preferencesDataStore("session")

/** Sesi disimpan di DataStore, dienkripsi AES-GCM dengan kunci di Android Keystore. */
object TokenStore {
    private lateinit var context: Context
    private val KEY = stringPreferencesKey("session")
    private const val ALIAS = "raport_session"
    private const val TRANSFORM = "AES/GCM/NoPadding"

    fun init(app: Context) { context = app.applicationContext }

    val session: Flow<Session?> by lazy { context.dataStore.data.map { decrypt(it[KEY]) } }

    suspend fun current(): Session? = session.first()

    suspend fun save(value: Session) {
        context.dataStore.edit { it[KEY] = encrypt(Gson().toJson(value)) }
    }

    /** Ubah sesi hanya bila masih ada (tidak menghidupkan sesi yang sudah logout). */
    suspend fun update(change: (Session) -> Session) {
        context.dataStore.edit { prefs ->
            decrypt(prefs[KEY])?.let { prefs[KEY] = encrypt(Gson().toJson(change(it))) }
        }
    }

    suspend fun clear() { context.dataStore.edit { it.clear() } }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(
            ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            .apply { init(spec) }.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORM).apply { init(Cipher.ENCRYPT_MODE, secretKey()) }
        val bytes = cipher.iv + cipher.doFinal(plain.toByteArray())
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun decrypt(data: String?): Session? = data?.let {
        runCatching {
            val bytes = Base64.decode(it, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORM)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, bytes, 0, 12))
            Gson().fromJson(String(cipher.doFinal(bytes, 12, bytes.size - 12)), Session::class.java)
        }.getOrNull()
    }
}
