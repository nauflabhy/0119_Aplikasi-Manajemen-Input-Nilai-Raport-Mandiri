package com.example.raportmandiri.data.remote

data class MapelNilaiDto(val mataPelajaranId: Int, val nama: String, val nilaiAkhir: Double? = null)
data class MapelSiswaData(val mataPelajaran: List<MapelNilaiDto>)
data class NilaiDto(val id: Int, val tugas: Double, val uts: Double, val uas: Double, val nilaiAkhir: Double)
data class NilaiFormData(val nilai: NilaiDto? = null)
data class HitungRequest(val tugas: Double, val uts: Double, val uas: Double)
data class HitungData(val nilaiAkhir: Double)
data class NilaiRequest(
    val tugas: Double,
    val uts: Double,
    val uas: Double,
    val nilaiAkhir: Double,
    // hanya diisi saat membuat nilai baru
    val siswaId: Int? = null,
    val kelasId: Int? = null,
    val semesterId: Int? = null,
    val mataPelajaranId: Int? = null
)
