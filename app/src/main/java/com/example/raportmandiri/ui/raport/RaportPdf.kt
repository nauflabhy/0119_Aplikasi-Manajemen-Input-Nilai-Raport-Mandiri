package com.example.raportmandiri.ui.raport

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.raportmandiri.data.remote.RaportData
import com.example.raportmandiri.ui.nilai.rapi
import java.io.OutputStream

/** PDF ukuran A4 berisi identitas, nilai akhir per mata pelajaran, dan tanggal cetak (REQ-34). */
fun tulisRaportPdf(data: RaportData, output: OutputStream) {
    val pdf = PdfDocument()
    val teks = Paint().apply { textSize = 12f; isAntiAlias = true }
    val tebal = Paint(teks).apply { typeface = Typeface.DEFAULT_BOLD }
    val judul = Paint(tebal).apply { textSize = 18f }
    var nomor = 0
    lateinit var page: PdfDocument.Page
    var y = 0f

    fun halamanBaru() {
        if (nomor > 0) pdf.finishPage(page)
        page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, ++nomor).create())
        y = 60f
    }

    fun baris(kiri: String, kanan: String = "", paint: Paint = teks) {
        if (y > 790f) halamanBaru()
        page.canvas.drawText(kiri, 50f, y, paint)
        page.canvas.drawText(kanan, 430f, y, paint)
        y += 22f
    }

    try {
        halamanBaru()
        baris("Nilai Raport", paint = judul)
        y += 12f
        baris("Nama: ${data.siswa.nama}")
        baris("NIS: ${data.siswa.nis}")
        baris("Kelas: ${data.kelas.nama}")
        baris("Semester: ${data.semester.jenis} ${data.semester.tahunAjaran}")
        y += 12f
        baris("Mata pelajaran", "Nilai akhir", tebal)
        data.mataPelajaran.forEach { baris(it.nama, it.nilaiAkhir?.rapi() ?: "Belum ada nilai") }
        y += 24f
        baris("Tanggal cetak: ${data.tanggalCetak.orEmpty()}")
        pdf.finishPage(page)
        pdf.writeTo(output)
    } finally {
        pdf.close()
    }
}
