package com.example.raportmandiri.data.remote

data class RaportSiswaDto(val nis: String, val nama: String)
data class RaportKelasDto(val nama: String)
data class RaportSemesterDto(val jenis: String, val tahunAjaran: String)
data class RaportData(
    val siswa: RaportSiswaDto,
    val kelas: RaportKelasDto,
    val semester: RaportSemesterDto,
    val mataPelajaran: List<MapelNilaiDto>,
    val tanggalCetak: String? = null // hanya dari endpoint cetak
)
