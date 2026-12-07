package com.example.raportmandiri.util

import android.util.Patterns
import com.example.raportmandiri.R
import com.example.raportmandiri.data.repository.AccountType

object Validators {

    fun name(value: String): UiText? = when {
        value.isBlank() -> UiText.Res(R.string.error_name_required)
        value.length < 3 -> UiText.Res(R.string.error_name_min_length)
        value.length > 100 -> UiText.Res(R.string.error_name_max_length)
        !value.all { it.isLetter() || it == ' ' || it == '.' || it == '\'' || it == '-' } ->
            UiText.Res(R.string.error_name_invalid)
        else -> null
    }

    fun email(value: String): UiText? = when {
        value.isBlank() -> UiText.Res(R.string.error_email_required)
        !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> UiText.Res(R.string.error_email_invalid)
        else -> null
    }

    fun passwordRequired(value: String): UiText? =
        if (value.isBlank()) UiText.Res(R.string.error_password_required) else null

    fun newPassword(value: String): UiText? = when {
        value.isBlank() -> UiText.Res(R.string.error_password_required)
        value.length < 8 -> UiText.Res(R.string.error_password_min_length)
        value.none { it.isLetter() } || value.none { it.isDigit() } ->
            UiText.Res(R.string.error_password_letter_digit)
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): UiText? = when {
        confirm.isBlank() -> UiText.Res(R.string.error_confirm_required)
        confirm != password -> UiText.Res(R.string.error_confirm_mismatch)
        else -> null
    }

    fun identity(type: AccountType, value: String): UiText? {
        val max = if (type == AccountType.SISWA) 20 else 25
        return when {
            value.isBlank() -> UiText.Res(R.string.error_identity_required, type.idLabel)
            !value.all { it.isDigit() } -> UiText.Res(R.string.error_identity_digits_only, type.idLabel)
            value.length < 5 || value.length > max ->
                UiText.Res(R.string.error_identity_length, type.idLabel, max)
            else -> null
        }
    }

    fun kelas(type: AccountType, value: String): UiText? = when {
        type == AccountType.SISWA && value.isBlank() -> UiText.Res(R.string.error_kelas_required)
        else -> null
    }
}