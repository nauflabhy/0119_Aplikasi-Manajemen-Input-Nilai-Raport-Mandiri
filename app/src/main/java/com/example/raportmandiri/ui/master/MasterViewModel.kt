package com.example.raportmandiri.ui.master

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.ApiError
import com.example.raportmandiri.data.remote.AturMapelRequest
import com.example.raportmandiri.data.remote.MasterDto
import com.example.raportmandiri.data.remote.MasterRequest
import com.example.raportmandiri.data.remote.RetrofitClient
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MasterTab(val path: String) { SEMESTER("semester"), KELAS("kelas"), MAPEL("mapel") }

/** Data dialog "Atur mata pelajaran" sebuah kelas. */
data class AturMapel(
    val kelas: MasterDto,
    val semester: List<MasterDto> = emptyList(),
    val semesterId: Int? = null,
    val mapel: List<MasterDto> = emptyList(),
    val dipilih: Set<Int> = emptySet(),
    val siap: Boolean = false
)

data class MasterUiState(
    val tab: MasterTab = MasterTab.SEMESTER,
    val search: String = "",
    val items: List<MasterDto> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val saving: Boolean = false,
    val formError: String? = null,
    val done: Int = 0,
    val atur: AturMapel? = null
)

class MasterViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _state = MutableStateFlow(MasterUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null
    private var aturJob: Job? = null

    init { load() }

    fun selectTab(tab: MasterTab) {
        _state.update { it.copy(tab = tab, search = "", items = emptyList()) }
        load()
    }

    fun onSearch(text: String) {
        _state.update { it.copy(search = text) }
        load(wait = 400)
    }

    fun load(wait: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(wait)
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val s = _state.value
                val items = api.getMaster(s.tab.path, s.search.trim().ifEmpty { null }).data.orEmpty()
                _state.update { it.copy(items = items, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = pesan(e)) }
            }
        }
    }

    fun simpan(id: Int?, body: MasterRequest) = aksi {
        val path = _state.value.tab.path
        if (id == null) api.addMaster(path, body) else api.editMaster(path, id, body)
    }

    fun hapus(id: Int) = aksi { api.deleteMaster(_state.value.tab.path, id) }

    fun bukaAtur(kelas: MasterDto) {
        _state.update { it.copy(atur = AturMapel(kelas), formError = null) }
        muatAtur(null)
    }

    fun muatAtur(semesterId: Int?) {
        val atur = _state.value.atur ?: return
        aturJob?.cancel()
        _state.update { it.copy(atur = atur.copy(semesterId = semesterId, siap = false), formError = null) }
        aturJob = viewModelScope.launch {
            try {
                val semester = api.getMaster("semester", null).data.orEmpty()
                    .filter { it.tahunAjaran == atur.kelas.tahunAjaran }
                val id = semesterId ?: semester.firstOrNull()?.id
                val mapel = api.getMaster("mapel", null).data.orEmpty()
                val dipilih = id?.let { api.getMapelKelas(atur.kelas.id, it).data }.orEmpty().toSet()
                _state.update { it.copy(atur = AturMapel(atur.kelas, semester, id, mapel, dipilih, true)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(formError = pesan(e)) }
            }
        }
    }

    fun toggle(mapelId: Int) = _state.update { s ->
        val a = s.atur ?: return@update s
        val baru = if (mapelId in a.dipilih) a.dipilih - mapelId else a.dipilih + mapelId
        s.copy(atur = a.copy(dipilih = baru))
    }

    fun simpanAtur() {
        val a = _state.value.atur ?: return
        val semesterId = a.semesterId ?: return
        aksi { api.setMapelKelas(a.kelas.id, AturMapelRequest(semesterId, a.dipilih.toList())) }
    }

    fun tutup() {
        aturJob?.cancel()
        _state.update { it.copy(atur = null, formError = null) }
    }

    private fun aksi(call: suspend () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, formError = null) }
        viewModelScope.launch {
            try {
                call()
                _state.update { it.copy(saving = false, atur = null, done = it.done + 1) }
                load()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(saving = false, formError = pesan(e)) }
            }
        }
    }

    private fun pesan(e: Exception): String {
        if (e is IOException) return "Tidak dapat terhubung ke server. Periksa koneksi Anda."
        val body = (e as? retrofit2.HttpException)?.response()?.errorBody()?.string()
        val error = runCatching { Gson().fromJson(body, ApiError::class.java) }.getOrNull()
        return error?.errors?.joinToString("\n") { it.message } ?: error?.message ?: e.message.orEmpty()
    }
}
