package com.example.raportmandiri.ui.nilai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.raportmandiri.data.remote.*
import com.google.gson.Gson
import java.io.IOException
import java.math.BigDecimal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun Double.rapi(): String = BigDecimal.valueOf(this).stripTrailingZeros().toPlainString()

/** null bila kosong atau bukan angka 0-100 dengan maksimal 2 desimal (REQ-22). */
fun nilaiValid(text: String): Double? =
    text.replace(',', '.').takeIf { it.matches(Regex("\\d{1,3}(\\.\\d{1,2})?")) }
        ?.toDouble()?.takeIf { it <= 100 }

data class NilaiUiState(
    val kelas: List<MasterDto> = emptyList(),
    val kelasId: Int? = null,
    val semester: List<MasterDto> = emptyList(),
    val semesterId: Int? = null,
    val search: String = "",
    val daftarSiswa: List<SiswaDto> = emptyList(),
    val siswa: SiswaDto? = null,
    val daftarMapel: List<MapelNilaiDto> = emptyList(),
    val mapel: MapelNilaiDto? = null,
    val tersimpan: NilaiDto? = null,
    val input: List<String> = listOf("", "", ""), // Tugas, UTS, UAS
    val total: Double? = null,
    val isLoading: Boolean = true,
    val busy: Boolean = false,
    val error: String? = null,      // gagal memuat
    val formError: String? = null,  // gagal Total / Simpan / Hapus
    val saved: Boolean = false
)

class NilaiViewModel : ViewModel() {
    private val api = RetrofitClient.api
    private val _state = MutableStateFlow(NilaiUiState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    init { load() }

    fun pilihKelas(id: Int) {
        _state.update { it.copy(kelasId = id, semesterId = null, daftarSiswa = emptyList()) }
        load()
    }

    fun pilihSemester(id: Int) {
        _state.update { it.copy(semesterId = id, daftarSiswa = emptyList()) }
        load()
    }

    fun cari(text: String) {
        _state.update { it.copy(search = text) }
        load(wait = 400)
    }

    fun pilihSiswa(siswa: SiswaDto) {
        _state.update { it.copy(siswa = siswa, daftarMapel = emptyList(), saved = false) }
        load()
    }

    fun pilihMapel(mapel: MapelNilaiDto) {
        _state.update {
            it.copy(mapel = mapel, tersimpan = null, input = listOf("", "", ""), total = null, saved = false)
        }
        load()
    }

    fun kembali() {
        if (_state.value.busy) return
        _state.update {
            if (it.mapel != null) it.copy(mapel = null, formError = null)
            else it.copy(siswa = null, formError = null, saved = false)
        }
        load()
    }

    /** Memuat data untuk langkah yang sedang tampil. */
    fun load(wait: Long = 0) {
        job?.cancel()
        _state.update { it.copy(isLoading = true, error = null, formError = null) }
        job = viewModelScope.launch {
            delay(wait)
            try {
                val s = _state.value
                when {
                    s.mapel != null -> {
                        val nilai = api.getNilaiForm(s.siswa!!.id, s.mapel.mataPelajaranId, s.kelasId!!, s.semesterId!!).data?.nilai
                        _state.update {
                            it.copy(
                                tersimpan = nilai,
                                input = nilai?.let { n -> listOf(n.tugas.rapi(), n.uts.rapi(), n.uas.rapi()) } ?: listOf("", "", ""),
                                total = null
                            )
                        }
                    }
                    s.siswa != null -> {
                        val list = api.getMapelSiswa(s.siswa.id, s.kelasId!!, s.semesterId!!).data?.mataPelajaran.orEmpty()
                        _state.update { it.copy(daftarMapel = list) }
                    }
                    else -> muatSiswa()
                }
                _state.update { it.copy(isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = pesan(e)) }
            }
        }
    }

    private suspend fun muatSiswa() {
        val kelas = api.getMaster("kelas", null).data.orEmpty()
        val pilih = kelas.find { it.id == _state.value.kelasId } ?: kelas.firstOrNull()
        val semester = api.getMaster("semester", null).data.orEmpty()
            .filter { it.tahunAjaran == pilih?.tahunAjaran }
        val semesterId = semester.find { it.id == _state.value.semesterId }?.id ?: semester.firstOrNull()?.id
        _state.update { it.copy(kelas = kelas, kelasId = pilih?.id, semester = semester, semesterId = semesterId) }

        val data = if (pilih != null && semesterId != null) {
            api.getSiswa(pilih.id, semesterId, _state.value.search.trim().ifEmpty { null }).data
        } else null
        val list = data?.asJsonObject?.getAsJsonArray("siswa")
            ?.map { Gson().fromJson(it, SiswaDto::class.java) }.orEmpty()
        _state.update { it.copy(daftarSiswa = list) }
    }

    fun ubahInput(index: Int, text: String) = _state.update {
        // Nilai berubah: Total lama tidak berlaku lagi (REQ-25)
        it.copy(input = it.input.toMutableList().apply { set(index, text) }, total = null, formError = null)
    }

    fun hitung() {
        val input = _state.value.input
        val n = input.mapNotNull(::nilaiValid)
        if (n.size != 3) return
        aksi {
            val hasil = api.hitungNilai(HitungRequest(n[0], n[1], n[2])).data?.nilaiAkhir
            _state.update { if (it.input == input) it.copy(total = hasil) else it }
        }
    }

    fun simpan() {
        val s = _state.value
        val n = s.input.mapNotNull(::nilaiValid)
        val total = s.total ?: return
        val siswa = s.siswa ?: return
        val mapel = s.mapel ?: return
        if (n.size != 3) return
        aksi {
            val body = NilaiRequest(n[0], n[1], n[2], total)
            val lama = s.tersimpan
            if (lama == null) {
                api.createNilai(
                    body.copy(siswaId = siswa.id, kelasId = s.kelasId, semesterId = s.semesterId, mataPelajaranId = mapel.mataPelajaranId)
                )
            } else {
                api.updateNilai(lama.id, body)
            }
            selesai()
        }
    }

    fun hapus() {
        val id = _state.value.tersimpan?.id ?: return
        aksi {
            api.deleteNilai(id)
            selesai()
        }
    }

    private fun selesai() {
        _state.update { it.copy(mapel = null, saved = true) }
        load()
    }

    private fun aksi(call: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, formError = null) }
        viewModelScope.launch {
            try {
                call()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(formError = pesan(e)) }
            } finally {
                _state.update { it.copy(busy = false) }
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
