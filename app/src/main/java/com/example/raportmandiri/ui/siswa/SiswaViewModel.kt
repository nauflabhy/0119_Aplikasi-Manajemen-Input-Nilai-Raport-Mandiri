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

data class SemesterItem(val id: Int, val label: String)

data class SiswaUiState(
    val semester: List<SemesterItem> = emptyList(),
    val semesterId: Int? = null,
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
                val body = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
                val apiError = runCatching {
                    com.google.gson.Gson().fromJson(body, com.example.raportmandiri.data.remote.ApiError::class.java)
                }.getOrNull()
                val detail = apiError?.errors?.joinToString { it.message } ?: apiError?.message
                _state.update { it.copy(isLoading = false, error = detail ?: e.message) }
            }
        }
    }
}
