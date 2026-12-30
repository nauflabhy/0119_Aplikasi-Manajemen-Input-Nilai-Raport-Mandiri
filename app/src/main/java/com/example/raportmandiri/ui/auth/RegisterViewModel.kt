package com.example.raportmandiri.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.R
import com.example.raportmandiri.data.remote.KelasDto
import com.example.raportmandiri.data.repository.AccountType
import com.example.raportmandiri.data.repository.ApiException
import com.example.raportmandiri.data.repository.AuthRepository
import com.example.raportmandiri.data.repository.RemoteAuthRepository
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
    val kelasOptions: List<KelasDto> = emptyList(),
    val selectedKelas: KelasDto? = null,
    val isKelasLoading: Boolean = false,
    val kode: String = "",
    val kodeError: UiText? = null,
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
    private val repository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    init {
        loadKelas()
    }

    fun loadKelas() {
        viewModelScope.launch {
            _state.update { it.copy(isKelasLoading = true) }
            repository.getKelas()
                .onSuccess { list ->
                    _state.update { it.copy(isKelasLoading = false, kelasOptions = list) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isKelasLoading = false,
                            errorMessage = e.message?.let { msg -> UiText.Dynamic(msg) }
                                ?: UiText.Res(R.string.register_kelas_load_failed)
                        )
                    }
                }
        }
    }

    fun onAccountTypeChange(type: AccountType) = _state.update {
        it.copy(accountType = type, identity = "", identityError = null, selectedKelas = null, kelasError = null, kode = "", kodeError = null)
    }
    fun onNameChange(v: String) = _state.update { it.copy(name = v, nameError = null) }
    fun onIdentityChange(v: String) = _state.update { it.copy(identity = v.filter(Char::isDigit), identityError = null) }
    fun onKelasSelected(nama: String) = _state.update { st ->
        st.copy(selectedKelas = st.kelasOptions.firstOrNull { it.nama == nama }, kelasError = null)
    }
    fun onKodeChange(v: String) = _state.update { it.copy(kode = v, kodeError = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, confirmError = null) }
    fun onConfirmChange(v: String) = _state.update { it.copy(confirmPassword = v, confirmError = null) }
    fun onErrorShown() = _state.update { it.copy(errorMessage = null) }

    fun register() {
        val s = _state.value
        if (s.isLoading) return

        val nameError = Validators.name(s.name.trim())
        val identityError = Validators.identity(s.accountType, s.identity)
        val kelasError = Validators.kelas(s.accountType, s.selectedKelas?.nama.orEmpty())
        val emailError = Validators.email(s.email.trim())
        val passwordError = Validators.newPassword(s.password)
        val confirmError = Validators.confirmPassword(s.password, s.confirmPassword)
        val kodeError = if (s.accountType == AccountType.GURU && s.kode.isBlank()) {
            UiText.Res(R.string.error_kode_required)
        } else null
        if (listOf(kodeError, nameError, identityError, kelasError, emailError, passwordError, confirmError).any { it != null }) {
            _state.update {
                it.copy(
                    kodeError = kodeError,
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
            val kelasId = if (s.accountType == AccountType.SISWA) s.selectedKelas?.id else null
            repository.register(s.accountType, s.name.trim(), s.identity, s.email.trim(), s.password, kelasId, s.kode.trim())
                .onSuccess { _state.update { it.copy(isLoading = false, isSuccess = true) } }
                .onFailure { e ->
                    // Pesan per kolom dari server (mis. "Email sudah digunakan")
                    val fe = (e as? ApiException)?.fieldErrors.orEmpty()
                    fun field(vararg keys: String): UiText? =
                        keys.firstNotNullOfOrNull { fe[it] }?.let { msg -> UiText.Dynamic(msg) }

                    _state.update { st ->
                        st.copy(
                            isLoading = false,
                            kodeError = field("kodeSekolah") ?: st.kodeError,
                            nameError = field("nama") ?: st.nameError,
                            identityError = field("nip", "nis") ?: st.identityError,
                            kelasError = field("kelasId") ?: st.kelasError,
                            emailError = field("email") ?: st.emailError,
                            passwordError = field("password") ?: st.passwordError,
                            // Snackbar hanya bila tidak ada pesan per kolom
                            errorMessage = if (fe.isEmpty()) {
                                e.message?.let { msg -> UiText.Dynamic(msg) }
                                    ?: UiText.Res(R.string.register_failed_default)
                            } else null
                        )
                    }
                }
        }
    }
}