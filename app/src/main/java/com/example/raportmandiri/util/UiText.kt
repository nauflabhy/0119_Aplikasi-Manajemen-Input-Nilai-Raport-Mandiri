package com.example.raportmandiri.util

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Teks yang bisa dikirim dari ViewModel tanpa ViewModel perlu tahu Context.
 * Res = teks dari strings.xml, Dynamic = teks mentah (misalnya pesan dari API).
 */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText

    class Res(@StringRes val id: Int, vararg val args: Any) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Dynamic -> value
        is Res -> stringResource(id, *args)
    }

    fun asString(context: Context): String = when (this) {
        is Dynamic -> value
        is Res -> context.getString(id, *args)
    }
}