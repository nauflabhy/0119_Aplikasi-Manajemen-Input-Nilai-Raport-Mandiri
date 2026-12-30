package com.example.raportmandiri.ui.siswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.KelasDto
import com.example.raportmandiri.data.remote.RetrofitClient
import com.example.raportmandiri.data.remote.SiswaDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SiswaUiState(
    val kelas: List<KelasDto> = emptyList(),
    val selectedId: Int? = null,
    val search: String = "",
    val siswa: List<SiswaDto> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class SiswaViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _state = MutableStateFlow(SiswaUiState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    init { load() }

    fun selectKelas(id: Int) {
        _state.update { it.copy(selectedId = id, siswa = emptyList()) }
        load()
    }

    fun onSearch(text: String) {
        _state.update { it.copy(search = text) }
        load(wait = 400)
    }

    fun load(wait: Long = 0) {
        job?.cancel() // hasil pencarian lama tidak boleh menimpa yang baru
        job = viewModelScope.launch {
            delay(wait)
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                if (_state.value.kelas.isEmpty()) {
                    val kelas = api.getDaftarKelas().data.orEmpty()
                    _state.update { it.copy(kelas = kelas, selectedId = kelas.firstOrNull()?.id) }
                }
                val s = _state.value
                val list = s.selectedId?.let {
                    api.getSiswa(it, s.search.trim().ifEmpty { null }).data
                }.orEmpty()
                _state.update { it.copy(siswa = list, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
                _state.update { it.copy(isLoading = false, error = detail ?: e.message) }
            }
        }
    }
}
