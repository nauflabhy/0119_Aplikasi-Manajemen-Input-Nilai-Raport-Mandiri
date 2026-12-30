package com.example.raportmandiri.ui.persetujuan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.PendaftarDto
import com.example.raportmandiri.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersetujuanUiState(
    val pendaftar: List<PendaftarDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class PersetujuanViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _state = MutableStateFlow(PersetujuanUiState())
    val state = _state.asStateFlow()

    fun load() = jalankan {}
    fun terima(id: Int) = jalankan { api.setujuiSiswa(id) }
    fun tolak(id: Int) = jalankan { api.tolakSiswa(id) }

    /** Jalankan aksi lalu muat ulang daftar; tombol nonaktif selama proses. */
    private fun jalankan(aksi: suspend () -> Unit) {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                aksi()
                val list = api.getPendaftar().data.orEmpty()
                _state.update { it.copy(pendaftar = list, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message.orEmpty()) }
            }
        }
    }
}
