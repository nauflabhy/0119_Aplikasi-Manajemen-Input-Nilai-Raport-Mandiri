package com.example.raportmandiri.ui.auth

import com.example.raportmandiri.data.repository.AccountType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.R
import com.example.raportmandiri.data.repository.AuthRepository
import com.example.raportmandiri.data.repository.RemoteAuthRepository
import com.example.raportmandiri.util.UiText
import com.example.raportmandiri.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val accountType: AccountType = AccountType.SISWA,
    val email: String = "",
    val password: String = "",
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel(
    private val repository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onAccountTypeChange(type: AccountType) = _state.update { it.copy(accountType = type) }
    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null) }
    fun onErrorShown() = _state.update { it.copy(errorMessage = null) }

    fun login() {
        val s = _state.value
        if (s.isLoading) return

        val emailError = Validators.email(s.email.trim())
        val passwordError = Validators.passwordRequired(s.password)
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.login(s.accountType, s.email.trim(), s.password)
                .onSuccess { _state.update { it.copy(isLoading = false, isSuccess = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = e.message?.let { msg -> UiText.Dynamic(msg) }
                            ?: UiText.Res(R.string.login_failed_default))
                    }
                }
        }
    }
}