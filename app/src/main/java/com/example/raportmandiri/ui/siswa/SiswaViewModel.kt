package com.example.raportmandiri.ui.siswa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.ApiError
import com.example.raportmandiri.data.remote.RegisterRequest
import com.example.raportmandiri.data.remote.UbahSiswaRequest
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

data class SemesterItem(val id: Int, val label: String)

data class SiswaUiState(
    val semester: List<SemesterItem> = emptyList(),
    val semesterId: Int? = null,
    val kelas: List<KelasDto> = emptyList(),
    val selectedId: Int? = null,
    val search: String = "",
    val siswa: List<SiswaDto> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val saving: Boolean = false,
    val formError: String? = null,
    val done: Int = 0 // bertambah tiap aksi berhasil, untuk menutup dialog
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

    fun selectSemester(id: Int) {
        _state.update { it.copy(semesterId = id, siswa = emptyList()) }
        load()
    }

    fun onSearch(text: String) {
        _state.update { it.copy(search = text) }
        load(wait = 400)
    }

    /** `data` bisa berupa array, atau objek yang membungkus array siswa. */
    private fun parseSiswa(data: com.google.gson.JsonElement?): List<SiswaDto> {
        if (data == null || data.isJsonNull) return emptyList()
        val array = if (data.isJsonArray) data.asJsonArray else {
            val obj = data.asJsonObject
            (obj.get("siswa") ?: obj.entrySet().firstOrNull { it.value.isJsonArray }?.value)
                ?.asJsonArray ?: error("Daftar siswa tidak ditemukan. Kolom data: ${obj.keySet()}")
        }
        return array.map { com.google.gson.Gson().fromJson(it, SiswaDto::class.java) }
    }

    fun tambah(nis: String, nama: String, kelasId: Int, email: String, password: String) = aksi {
        api.tambahSiswa(
            RegisterRequest(role = "siswa", nis = nis, kelasId = kelasId, nama = nama, email = email, password = password)
        )
    }

    fun ubah(id: Int, nis: String, nama: String, kelasId: Int) =
        aksi { api.ubahSiswa(id, UbahSiswaRequest(nis, nama, kelasId)) }

    fun hapus(id: Int) = aksi { api.hapusSiswa(id) }

    fun resetForm() = _state.update { it.copy(formError = null) }

    private fun aksi(call: suspend () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, formError = null) }
        viewModelScope.launch {
            try {
                call()
                _state.update { it.copy(saving = false, done = it.done + 1) }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, formError = pesan(e)) }
            }
        }
    }

    private fun pesan(e: Exception): String {
        val body = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
        val error = runCatching { com.google.gson.Gson().fromJson(body, ApiError::class.java) }.getOrNull()
        return error?.errors?.joinToString("\n") { it.message } ?: error?.message ?: e.message.orEmpty()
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
                if (_state.value.semester.isEmpty()) {
                    // Nama kolom semester belum dipastikan, jadi label dirangkai dari yang tersedia
                    val items = api.getSemester().data.orEmpty().map { o ->
                        // Gabungkan semua teks (mis. Ganjil + tahun ajaran), kecuali tanggal
                        val label = o.entrySet().map { it.value }
                            .filter { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                            .map { it.asString }
                            .filterNot { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}.*")) }
                            .joinToString(" ")
                        val id = o.get("id").asInt
                        SemesterItem(id, label.ifEmpty { "Semester $id" })
                    }
                    _state.update { it.copy(semester = items, semesterId = items.firstOrNull()?.id) }
                }
                val s = _state.value
                val kelasId = s.selectedId
                val semesterId = s.semesterId
                val list = if (kelasId != null && semesterId != null) {
                    parseSiswa(api.getSiswa(kelasId, semesterId, s.search.trim().ifEmpty { null }).data)
                } else emptyList()
                _state.update { it.copy(siswa = list, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = pesan(e)) }
            }
        }
    }
}
