# 📱 Aplikasi Manajemen Input Nilai Raport Mandiri

Aplikasi berbasis Android untuk memudahkan guru atau wali kelas dalam mengelola data siswa, menginput nilai mata pelajaran, menghitung nilai akhir secara otomatis, serta mencetak/mengekspor raport secara mandiri.

---

## 📋 Daftar Isi
- [Fitur Utama](#-fitur-utama)
- [Jadwal Progres Pengerjaan](#-jadwal-progres-pengerjaan)
- [Teknologi yang Digunakan](#-teknologi-yang-digunakan)
- [Cara Menjalankan Proyek](#-cara-menjalankan-proyek)

---

## ✨ Fitur Utama
- **Manajemen Master Data:** Tambah, lihat, ubah, dan hapus (CRUD) data kelas, mata pelajaran, dan siswa.
- **Input & Kalkulasi Nilai:** Input nilai komponen (Tugas, UTS, UAS) dengan perhitungan nilai akhir dan predikat otomatis.
- **Pratinjau & Ekspor Raport:** Menampilkan ringkasan nilai raport per siswa dan ekspor ke format PDF/Excel.

---

## 📅 Jadwal Progres Pengerjaan

Proyek ini dikerjakan secara bertahap selama **8 Minggu** dengan target *milestone* mingguan sebagai berikut:

### Fase 1: Analisis & Perancangan Sistem
- [ ] **Minggu 9: Pembuatan Dokumen SRS**
  - Menentukan ruang lingkup aplikasi.
  - Mendata kebutuhan fungsional dan non-fungsional.
  - Menyelesaikan draf dokumen *Software Requirements Specification* (SRS). [DALAM PROGRES]
  - Pembuatan Use Case Diagram, Activity Diagram, ERD, RAT, Flow diagram
  - Perancangan struktur tabel database MySQL
  - Pembuatan wireframe alur aplikasi multi-halaman

### Fase 2: 
- [ ] **Minggu 10: Setup Project & Autentikasi** 🔄 *(sedang dikerjakan)*
  - [x] Setup project Android (Kotlin, Jetpack Compose, Material 3) dan dependensi Gradle
  - [x] Struktur folder MVVM (data, navigation, ui, util)
  - [x] Navigation Compose (rute Login, Register, Dashboard)
  - [x] UI Login dan Register beserta validasi form
  - [x] `LoginViewModel` dan `RegisterViewModel` (state dengan StateFlow)
  - [x] Endpoint `register`, `login`, `refresh`, dan `logout` dengan JWT 
  - [x] Integrasi Retrofit dan penyimpanan token di DataStore 

### Fase 3:     
- [ ] **Minggu 11: Penyempurnaan Form Autentikasi & Resource UI** 🔄 *(sedang dikerjakan)*
  - [x] Menambahkan input **Nama Lengkap** pada halaman Register beserta validasi (wajib diisi, 3–100 karakter, hanya huruf, spasi, titik, apostrof, dan strip)
  - [x] Memperluas kontrak `AuthRepository.register()` dengan parameter `name`
  - [x] Memindahkan seluruh teks UI ke `strings.xml` dan seluruh ukuran/jarak ke `dimens.xml`
  - [x] Membuat `UiText` agar `ViewModel` dapat mengirim pesan dari `strings.xml` tanpa bergantung pada `Context`
  - [x] Menyesuaikan `Validators`, `LoginViewModel`, dan `RegisterViewModel` agar memakai `UiText` untuk pesan error
  - [x] Setup backend (Node.js + Express + MySQL) 
  - [x] Endpoint `register`, `login`, `refresh`, dan `logout` dengan JWT 
  - [x] Integrasi Retrofit dan penyimpanan token di DataStore (menggantikan `FakeAuthRepository`) 
     
  ### Fase 4:     
- [ ] **Minggu 12: 
  - [x] Menambahkan input Kelas pada halaman Register untuk siswa dengan menggunakan dropdown
  - [x] Setup backend (Node.js + Express + Sequelize + MySQL) dengan struktur `controllers`, `services`, `routes`, `validations`, dan `middlewares`
  - [x] Endpoint `register` (Guru dan Siswa), `login`, `refresh` (rotasi token), dan `logout` dengan JWT access token + refresh token
  - [x] Keamanan autentikasi: hash password bcrypt, pesan login generik, akun terkunci 15 menit setelah 5x gagal, validasi input per kolom
  - [x] Otorisasi berbasis peran (Guru/Siswa) di sisi server
  - [x] Endpoint dasbor: daftar semester, kelas, siswa per kelas (dengan pencarian nama/NIS), dan mata pelajaran per siswa
  - [x] Endpoint input nilai: hitung Total (bobot Tugas 30%, UTS 30%, UAS 40%), CRUD nilai, validasi nilai 0-100
  - [x] Endpoint raport Siswa dan data cetak PDF
  - [x] Integrasi Retrofit di Android: `RetrofitClient`, `ApiService`, DTO, dan `RemoteAuthRepository`
  - [x] Registrasi Guru dan Siswa tersambung ke backend; data tersimpan di tabel `guru` dan `siswa`, dengan pesan error per kolom dari server
  - [x] Login tersambung ke backend
  - [x] Penyimpanan token di DataStore 
  - [x] Refresh token otomatis dan logout di aplikasi 
  - [x] Dasbor berdasarkan peran (Guru/Siswa) 
  - [x] Menyesuaikan backend dengan SRS bagian 3.5 (CRUDS Semester, Kelas, Siswa, dan Mata Pelajaran)

  ### Fase 5:
- [ ] **Minggu 13: Fitur Utama Guru dan Siswa** 🔄 *(sedang dikerjakan)*
  - [x] Halaman Data Master (Semester, Kelas, Mata Pelajaran): tambah, lihat, ubah, hapus, cari, dan penempatan mata pelajaran per kelas
  - [x] Halaman Daftar Siswa (Guru): tambah, lihat, ubah, hapus, dan cari berdasarkan nama atau NIS
  - [x] Halaman Input Nilai (Guru): Tugas, UTS, UAS, tombol Total dan Simpan, ubah serta hapus nilai
  - [x] Halaman Nilai Raport (Siswa) dan Cetak PDF, disimpan di perangkat serta bisa dibuka atau dibagikan
  - [x] Kode sekolah untuk registrasi Guru, dengan batas percobaan gagal
  - [x] Pilihan masuk sebagai Guru atau Siswa di halaman Login
  - [x] Halaman Persetujuan Siswa: Guru menerima atau menolak akun yang baru mendaftar
  - [x] Pengujian backend (smoke test dan data master) di MariaDB
  - [x] Pengujian seluruh alur di emulator atau HP
  - [x] Penyimpanan draf nilai di perangkat
     
