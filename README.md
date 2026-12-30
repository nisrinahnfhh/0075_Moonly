**Progress Mingguan**

**Minggu 1 (15 November 2026 - 22 November 2026)**

- Inisialisasi Repositori & Deskripsi Proyek (`HASH`): Initial commit dan penulisan deskripsi proyek pada README.
- Penyusunan SRS Bab 1: Introduction (`HASH`): Tujuan dokumen, konvensi dokumen, target pembaca, cakupan proyek, referensi, serta singkatan.

**Minggu 2 (23 November 2026 - 29 November 2026)**

- Penyusunan SRS Bab 2: Overall Description (`HASH`): Gambaran produk, fitur utama, kelas pengguna, lingkungan operasi, batasan desain dan implementasi, serta asumsi dan dependensi.
- Penyusunan SRS Bab 3: System Features (`HASH`): Kebutuhan fungsional autentikasi (JWT dan refresh token), siklus, log harian, gejala kustom, pengingat, profil, prediksi haid dan masa subur, serta ekspor CSV.

**Minggu 3 (30 November 2026 - 4 December 2026)**

- Penyelesaian SRS Bab 4: External Interface Requirements (`HASH`): Antarmuka pengguna, perangkat keras, perangkat lunak, dan komunikasi.
- Penyelesaian SRS Bab 5 & 6: Nonfunctional dan Other Requirements (`HASH`): Kebutuhan kinerja, keamanan, kualitas perangkat lunak, kebutuhan database, serta glosarium.
- Revisi SRS (`HASH`): Perbaikan SRS berdasarkan masukan instruktur dan finalisasi dokumen.

**Minggu 4 (5 December 2026 - 13 December 2026)**

- Inisialisasi Backend & Database (`HASH`, `HASH`, `HASH`): Setup project Node.js dengan Express, konfigurasi environment `.env.example`, koneksi MySQL, dan skema database (users, refresh_tokens, cycles, daily_logs, reminders, custom_symptoms, log_symptom).
- Utilitas & Middleware (`HASH`, `HASH`, `HASH`, `HASH`): Fungsi validasi, pembuat access token dan refresh token, pembungkus handler async, pengecekan kepemilikan data, dan middleware autentikasi JWT.
- Autentikasi (`HASH`): Endpoint register, login, refresh token, dan logout dengan JWT dan refresh token yang disimpan di database.
- CRUDS Siklus (`HASH`): Tambah, lihat, ubah, hapus, dan cari siklus berdasarkan bulan dan tahun, dengan validasi tanggal dan perhitungan panjang siklus.
- CRUDS Gejala Kustom (`HASH`): Tambah, lihat, ubah, hapus, dan cari gejala dengan validasi nama unik per pengguna.
- CRUDS Log Harian (`HASH`): Tambah, lihat, ubah, hapus, dan filter log berdasarkan tanggal atau gejala, dengan relasi gejala melalui tabel log_symptom.
- Pengingat & Profil (`HASH`, `HASH`): Lihat dan ubah pengingat, serta lihat profil, ubah profil, dan ganti password.
- Server Utama (`HASH`): Pemasangan seluruh route, otorisasi per akun, dan penanganan error.

**Minggu 5 (14 December 2026 - 30 December 2026)**

- Inisialisasi Aplikasi Android (`HASH`, `HASH`, `HASH`): Pembuatan project Kotlin Jetpack Compose, penambahan dependency (Navigation Compose, Retrofit, DataStore), izin internet, tema warna Moonly, dan struktur package MVVM (model, service, local, repository, viewmodel, screen).
- Koneksi ke Backend (`HASH`, `HASH`, `HASH`): Model data JSON, daftar endpoint Retrofit, penyimpanan token dengan DataStore, interceptor header Authorization, dan penyegaran access token otomatis menggunakan refresh token.
- Autentikasi Aplikasi (`HASH`, `HASH`): Layar Login dan Register dengan validasi input, pemilih tanggal lahir, serta logout.
- Beranda dan Siklus (`HASH`, `HASH`, `HASH`): Beranda dengan hari siklus, fase, prediksi haid berikutnya, ovulasi, dan masa subur, serta CRUDS siklus (tambah, lihat, ubah, hapus dengan konfirmasi, dan cari berdasarkan bulan dan tahun).
- Log Harian dan Gejala Kustom (`HASH`, `HASH`, `HASH`): CRUDS log harian (mood, tingkat nyeri, kram, gejala, catatan) dan CRUDS gejala kustom, lengkap dengan pencarian dan validasi.
- Pengingat dan Profil (`HASH`, `HASH`): Lihat dan ubah pengingat, serta profil pengguna dan ganti password.
- Kalender dan Statistik (`HASH`, `HASH`): Kalender bulanan berwarna (haid, masa subur, ovulasi) dan grafik batang panjang siklus.
- Ekspor CSV (`HASH`): Ekspor data siklus dan log harian ke file CSV di penyimpanan lokal, daftar berkas, pencarian nama berkas, dan pembaca isi berkas.
- Data Contoh dan Dokumentasi API (`HASH`, `HASH`): Seed 3 data untuk tiap tabel dan dokumentasi Swagger dengan contoh isian.
- Finishing (`HASH`, `HASH`): Logo dan ikon aplikasi, perbaikan tampilan dan bug, serta pengujian seluruh fitur.


# **Tata Cara Menggunakan Aplikasi Moonly**

### **1. Daftar dan Masuk**

1. Pengguna baru dapat mengetuk **Belum punya akun? Daftar**, kemudian mengisi nama, email, tanggal lahir, dan kata sandi (minimal 8 karakter).
2. Setelah berhasil mendaftar, aplikasi akan kembali ke halaman Login.
3. Masukkan email dan kata sandi yang telah didaftarkan, kemudian ketuk **Masuk**.
4. Sesi login tersimpan sehingga aplikasi dapat langsung membuka halaman Beranda pada penggunaan berikutnya.

### **2. Beranda**

Menampilkan informasi hari ke berapa siklus saat ini beserta fasenya, tanggal perkiraan haid berikutnya, rata-rata panjang siklus, dan perkiraan masa subur.

Tersedia beberapa tombol akses cepat, yaitu **Catat Siklus**, **Log Harian**, **Kalender**, dan **Statistik**. Perlu diperhatikan bahwa seluruh prediksi hanya berupa estimasi dan bukan saran medis.

### **3. Mencatat Siklus**

1. Buka tab **Siklus**, kemudian ketuk tombol **+**.
2. Pilih tanggal mulai dan tanggal selesai haid.
3. Pilih intensitas aliran haid dan isi catatan jika diperlukan.
4. Ketuk **Simpan** untuk menyimpan data.
5. Untuk mengubah data, ketuk ikon pensil. Untuk menghapus, ketuk ikon tempat sampah, kemudian lakukan konfirmasi.
6. Gunakan fitur pencarian dengan memilih bulan dan tahun, lalu ketuk **Cari**. Ketuk **Reset** untuk menampilkan seluruh data siklus.

### **4. Mengisi Log Harian**

1. Buka tab **Log**, kemudian ketuk tombol **+** atau tombol **Log Harian** pada Beranda.
2. Pilih tanggal, mood, tingkat nyeri (0–10), aktifkan pilihan **Kram** jika mengalami kram, pilih gejala, dan isi catatan jika diperlukan.
3. Ketuk **Simpan** untuk menyimpan log harian.
4. Setiap tanggal hanya dapat memiliki satu log.
5. Untuk mengubah atau menghapus log, gunakan ikon yang tersedia pada masing-masing data.
6. Gunakan fitur pencarian berdasarkan tanggal atau gejala dengan mengetuk **Cari**.

### **5. Mengelola Gejala Kustom**

1. Buka tab **Log**, kemudian ketuk menu **Gejala** di bagian kanan atas. Fitur ini juga dapat diakses melalui **Profil → Kelola Gejala Kustom**.
2. Ketuk tombol **+**, masukkan nama gejala, kemudian ketuk **Simpan**. Nama gejala harus unik.
3. Untuk mengubah gejala, ketuk ikon pensil. Untuk menghapus, ketuk ikon tempat sampah.
4. Gejala yang dihapus akan dilepaskan dari log yang menggunakannya, tetapi data log tetap tersimpan.
5. Gunakan kolom pencarian untuk mencari gejala berdasarkan nama, kemudian ketuk **Cari**.

### **6. Kalender dan Statistik**

1. Buka halaman **Beranda**, kemudian ketuk **Kalender**.
2. Kalender menampilkan penanda warna berdasarkan kondisi siklus:
   - Merah: hari haid.
   - Biru muda: masa subur.
   - Ungu: ovulasi.
   - Garis tepi: tanggal hari ini.
3. Gunakan tombol **Sebelumnya** dan **Berikutnya** untuk berpindah bulan.
4. Ketuk tanggal tertentu untuk mengisi log harian pada tanggal tersebut.
5. Ketuk **Statistik** untuk melihat grafik panjang siklus maksimal enam siklus terakhir beserta nilai rata-ratanya. Grafik membutuhkan minimal dua data siklus.

### **7. Pengingat**

1. Buka tab **Pengingat** untuk melihat daftar pengingat.
2. Geser saklar untuk mengaktifkan atau menonaktifkan pengingat.
3. Ketuk ikon pensil untuk mengubah judul, jenis, tanggal, dan jam pengingat.

*Catatan: Pengingat hanya disimpan sebagai data di dalam aplikasi dan belum menghasilkan notifikasi di luar aplikasi.*

### **8. Profil**

1. Buka tab **Profil** untuk melihat dan mengelola informasi akun.
2. Pengguna dapat mengubah nama, email, tanggal lahir, dan rata-rata panjang siklus.
3. Setelah melakukan perubahan, ketuk **Simpan Perubahan**.
4. Untuk mengganti kata sandi, masukkan kata sandi lama dan kata sandi baru, kemudian ketuk **Ganti Password**.

### **9. Ekspor Laporan CSV**

1. Buka menu **Profil → Ekspor Laporan dan Berkas CSV**.
2. Ketuk **Ekspor Data Siklus dan Log ke CSV**.
3. Berkas akan tersimpan di penyimpanan lokal aplikasi dan ditampilkan dalam daftar berkas.
4. Ketuk salah satu berkas untuk membaca isinya.
5. Gunakan kolom pencarian untuk menemukan berkas berdasarkan nama.

### **10. Keluar**

1. Buka tab **Profil**.
2. Ketuk tombol **Keluar**.
3. Lakukan konfirmasi untuk keluar dari akun.
4. Setelah berhasil, aplikasi akan kembali ke halaman Login.
