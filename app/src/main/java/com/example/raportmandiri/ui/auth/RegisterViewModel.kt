package com.example.raportmandiri.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.R
import com.example.raportmandiri.data.repository.AccountType
import com.example.raportmandiri.data.repository.AuthRepository
import com.example.raportmandiri.data.repository.FakeAuthRepository
import com.example.raportmandiri.util.UiText
import com.example.raportmandiri.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val accountType: AccountType = AccountType.SISWA,
    val name: String = "",
    val identity: String = "",
    val kelas: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: UiText? = null,
    val identityError: UiText? = null,
    val kelasError: UiText? = null,
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val confirmError: UiText? = null,
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(
    private val repository: AuthRepository = FakeAuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onAccountTypeChange(type: AccountType) =
        _state.update { it.copy(accountType = type, identity = "", identityError = null, kelas = "", kelasError = null) }
    fun onNameChange(v: String) = _state.update { it.copy(name = v, nameError = null) }
    fun onIdentityChange(v: String) = _state.update { it.copy(identity = v.filter(Char::isDigit), identityError = null) }
    fun onKelasChange(v: String) = _state.update { it.copy(kelas = v, kelasError = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, confirmError = null) }
    fun onConfirmChange(v: String) = _state.update { it.copy(confirmPassword = v, confirmError = null) }
    fun onErrorShown() = _state.update { it.copy(errorMessage = null) }

    fun register() {
        val s = _state.value
        if (s.isLoading) return

        val nameError = Validators.name(s.name.trim())
        val identityError = Validators.identity(s.accountType, s.identity)
        val kelasError = Validators.kelas(s.accountType, s.kelas)
        val emailError = Validators.email(s.email.trim())
        val passwordError = Validators.newPassword(s.password)
        val confirmError = Validators.confirmPassword(s.password, s.confirmPassword)
        if (listOf(nameError, identityError, kelasError, emailError, passwordError, confirmError).any { it != null }) {
            _state.update {
                it.copy(
                    nameError = nameError,
                    identityError = identityError,
                    kelasError = kelasError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val selectedKelas = if (s.accountType == AccountType.SISWA) s.kelas else null
            repository.register(s.accountType, s.name.trim(), s.identity, s.email.trim(), s.password, selectedKelas)
                .onSuccess { _state.update { it.copy(isLoading = false, isSuccess = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = e.message?.let { msg -> UiText.Dynamic(msg) }
                            ?: UiText.Res(R.string.register_failed_default))
                    }
                }
        }
    }
}