package com.example.raportmandiri.ui.raport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.ApiError
import com.example.raportmandiri.data.remote.MasterDto
import com.example.raportmandiri.data.remote.RaportData
import com.example.raportmandiri.data.remote.RetrofitClient
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RaportUiState(
    val kelas: MasterDto? = null,
    val semester: List<MasterDto> = emptyList(),
    val semesterId: Int? = null,
    val data: RaportData? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val menyiapkan: Boolean = false,
    val cetak: RaportData? = null,   // data yang akan ditulis ke PDF
    val pilihLokasi: Boolean = false, // minta layar membuka pemilih lokasi simpan
    val cetakError: String? = null
)

class RaportViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _state = MutableStateFlow(RaportUiState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    init { load() }

    fun pilihSemester(id: Int) {
        _state.update { it.copy(semesterId = id) }
        load()
    }

    fun load() {
        job?.cancel()
        _state.update { it.copy(isLoading = true, data = null, error = null, cetakError = null) }
        job = viewModelScope.launch {
            try {
                // Untuk Siswa, server hanya mengembalikan kelasnya sendiri (REQ-15)
                val kelas = api.getMaster("kelas", null).data?.firstOrNull()
                val semester = api.getMaster("semester", null).data.orEmpty()
                    .filter { it.tahunAjaran == kelas?.tahunAjaran }
                val id = semester.find { it.id == _state.value.semesterId }?.id ?: semester.firstOrNull()?.id
                val data = if (kelas != null && id != null) api.getRaport(kelas.id, id).data else null
                _state.update {
                    it.copy(kelas = kelas, semester = semester, semesterId = id, data = data, isLoading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = pesan(e)) }
            }
        }
    }

    fun siapkanCetak() {
        val s = _state.value
        val kelasId = s.kelas?.id ?: return
        val semesterId = s.semesterId ?: return
        if (s.menyiapkan) return
        _state.update { it.copy(menyiapkan = true, cetakError = null) }
        viewModelScope.launch {
            try {
                // Ambil data terbaru; server menolak bila belum ada nilai (REQ-35)
                val data = api.getCetakRaport(kelasId, semesterId).data
                _state.update { it.copy(menyiapkan = false, cetak = data, pilihLokasi = data != null) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(menyiapkan = false, cetakError = pesan(e)) }
            }
        }
    }

    fun lokasiDiminta() = _state.update { it.copy(pilihLokasi = false) }

    fun gagalSimpan(message: String) = _state.update { it.copy(cetakError = message) }

    private fun pesan(e: Exception): String {
        if (e is IOException) return "Tidak dapat terhubung ke server. Periksa koneksi Anda."
        val body = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
        val error = runCatching { Gson().fromJson(body, ApiError::class.java) }.getOrNull()
        return error?.message ?: e.message.orEmpty()
    }
}
