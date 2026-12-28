## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek akhir SisaBisa yang direkonstruksi berdasarkan riwayat git commit:

📅 **Minggu 1 (19 November 2026)**
- **Perancangan SRS** (`3729737`, `78d8ec1`): Penyusunan dokumen Software Requirements Specification (SRS) yang mencakup analisis kebutuhan sistem, kebutuhan fungsional dan nonfungsional, serta fitur utama aplikasi SisaBisa sebagai acuan pengembangan proyek.

📅 **Minggu 2 (21 November 2026)**
- **Inisialisasi & Setup Project** (`376a9b9`, `448b304`): Setup proyek Android menggunakan Kotlin dan Jetpack Compose, konfigurasi dependency pada `app/build.gradle.kts`, serta pengaturan version catalog untuk mengelola versi library yang digunakan.
- **Resource & Tema Aplikasi** (`0315ca9`, `cce50a2`, `01058b0`, `3319150`, `ece9097`): Pembuatan resource string, dimensi, dan warna aplikasi, serta konfigurasi tema Material 3 dan tipografi sebagai dasar tampilan antarmuka SisaBisa.
- **Dokumentasi Project Setup** (`0e3c0d6`): Penambahan dokumentasi progress Week 10 pada README.

📅 **Minggu 3 (29 November 2026)**
- **Sistem Autentikasi** (`83ddea9`): Pembuatan Welcome Screen, Login Screen, dan Register Screen, termasuk form input serta validasi sederhana untuk simulasi proses masuk dan pendaftaran pengguna.
- **Dashboard & Navigasi** (`20697d6`, `9934ea0`, `8b5fbda`): Pembuatan Home Screen sebagai halaman utama setelah pengguna masuk, penambahan tombol Logout, serta implementasi navigasi antarhalaman menggunakan Navigation Compose.
- **Konfigurasi Build Project** (`e9e80c0`, `c815176`, `cc1a1cf`): Penyesuaian konfigurasi Gradle dan version catalog untuk mendukung kebutuhan pengembangan aplikasi.
- **Dokumentasi UI Dasar** (`90b7432`): Pembaruan README untuk mencatat progress implementasi UI dasar aplikasi pada Week 11.

📅 **Minggu 4 (5 Desember 2026)**
- **Manajemen Bahan & Stok** (`879203d`, `92b7d9b`, `288f5d9`): Implementasi halaman pengelolaan bahan makanan yang menampilkan nama bahan, jumlah, satuan, kategori, dan tanggal kedaluwarsa, serta fitur tambah, ubah, hapus, dan pencarian data bahan.
- **Pemantauan Kedaluwarsa** (`879203d`, `288f5d9`): Pembuatan halaman pemantauan bahan makanan berdasarkan tanggal kedaluwarsa untuk membantu pengguna mengetahui bahan yang perlu segera digunakan.
- **Manajemen Resep** (`879203d`, `4577dda`, `358da2d`): Pembuatan halaman daftar resep, pencarian resep, dan detail resep yang menampilkan deskripsi, daftar bahan, serta langkah-langkah memasak.
- **Manajemen Favorit** (`879203d`, `288f5d9`): Implementasi fitur penambahan dan penghapusan resep favorit serta halaman daftar resep yang telah disimpan pengguna.
- **Catatan Pribadi Resep** (`288f5d9`): Penambahan pengelolaan catatan pribadi pada resep favorit agar pengguna dapat menulis, mengubah, dan menyimpan catatan untuk resep yang disukai.
- **Manajemen Daftar Belanja** (`879203d`, `7aadf61`, `288f5d9`): Implementasi fitur tambah, ubah, hapus, dan pencarian item belanja, serta aksi menandai item sebagai sudah dibeli.
- **Model & Repository Data** (`92b7d9b`, `4577dda`, `7aadf61`, `358da2d`): Pembuatan model data Ingredient, Recipe, dan ShoppingItem serta DummyRepository sebagai penyedia data awal bahan makanan, resep, dan daftar belanja.
- **Navigasi Fitur Aplikasi** (`2c07bb7`, `100613b`, `07d3314`): Integrasi halaman stok, kedaluwarsa, resep, favorit, dan daftar belanja ke dalam navigasi aplikasi serta penambahan menu fitur pada Home Screen.
- **Konfigurasi UI & Emulator** (`7149f38`, `ff5d58c`, `e96da41`): Penyesuaian dependency Material Icons Extended untuk kebutuhan ikon antarmuka serta penambahan konfigurasi Device Manager Android Studio untuk pengujian aplikasi.

📅 **Minggu 5 (12 Desember 2026)** 
- **Inisialisasi Backend** (`24ae54c`): Persiapan proyek backend menggunakan Node.js dan Express.js, termasuk konfigurasi struktur folder, dependency, dan server untuk mendukung pengembangan API aplikasi SisaBisa.
- **Konfigurasi Database Cloud** (`24ae54c`): Pembuatan database PostgreSQL menggunakan Supabase serta konfigurasi koneksi database antara backend dan database cloud.
- **Implementasi Struktur Database** (`24ae54c`): Pembuatan empat tabel utama, yaitu `users`, `ingredients`, `favorite_recipes`, dan `shopping_items`, sesuai dengan rancangan database pada SRS.
- **Implementasi API Registrasi** (`24ae54c`): Pembuatan endpoint registrasi pengguna dengan validasi data dan penyimpanan password dalam bentuk hash ke database.
- **Implementasi API Login** (`24ae54c`): Pembuatan endpoint login dengan proses verifikasi email dan password serta pemberian token autentikasi kepada pengguna.
- **Implementasi JWT Authentication** (`24ae54c`): Penerapan Access Token dan Refresh Token untuk autentikasi pengguna, termasuk middleware untuk memeriksa validitas Access Token sebelum pengguna mengakses endpoint yang dilindungi.
- **Implementasi Endpoint Profil Pengguna** (`24ae54c`): Pembuatan endpoint `GET /api/auth/me` untuk mengambil informasi pengguna yang sedang login berdasarkan identitas pada Access Token.
- **Implementasi Refresh Access Token** (`24ae54c`): Pembuatan endpoint `POST /api/auth/refresh` untuk menghasilkan Access Token baru menggunakan Refresh Token ketika Access Token sebelumnya sudah tidak berlaku.
- **Pengujian Backend** (`24ae54c`): Pengujian koneksi database, registrasi, login, autentikasi token, pengambilan profil pengguna, dan proses refresh Access Token untuk memastikan endpoint autentikasi berjalan sesuai kebutuhan.

📅 **Minggu 6 (19 Desember 2026)**
- **Implementasi CRUD Manajemen Bahan Makanan** (`1307814`): Pengembangan endpoint API untuk mengelola data bahan makanan (*ingredients*), meliputi penambahan, pengambilan, pengubahan, penghapusan, dan pencarian data bahan berdasarkan pengguna yang sedang login.
- **Otomatisasi Daftar Belanja Berdasarkan Stok** (`54343e3`): Penambahan mekanisme otomatis untuk memasukkan bahan makanan ke daftar belanja ketika jumlah stok bahan mencapai nol, sehingga pengguna dapat mengetahui bahan yang perlu dibeli kembali.
- **Implementasi CRUD Daftar Belanja** (`5ee0671`): Pengembangan endpoint API untuk mengelola daftar belanja (*shopping list*), meliputi penambahan, pengambilan, pengubahan, penghapusan, dan pencarian item belanja.
- **Implementasi CRUD Resep Favorit** (`12f1743`): Pengembangan endpoint API untuk mengelola resep favorit pengguna, termasuk menyimpan informasi resep dari API eksternal TheMealDB, menampilkan daftar resep favorit, mengubah catatan pribadi, menghapus resep favorit, serta melakukan pencarian resep berdasarkan nama.
- **Pengujian API Daftar Belanja dan Resep Favorit** (`5ee0671`, `12f1743`): Pengujian endpoint penambahan, pengambilan, pengubahan, dan penghapusan data, termasuk pengujian respons ketika resep yang sama ditambahkan kembali ke daftar favorit untuk memastikan data duplikat dapat ditangani.
- **Dokumentasi Backend** (`f8123b9`): Pembaruan README pada repository untuk mendokumentasikan konfigurasi backend dan informasi API yang telah dikembangkan sebagai panduan penggunaan dan pengembangan proyek.
- **Persiapan Integrasi Retrofit** (`1c6fe26`): Penambahan dependency Retrofit dan Gson Converter pada konfigurasi Gradle aplikasi Android sebagai persiapan untuk menghubungkan aplikasi Kotlin dengan backend melalui REST API.

📅 **Minggu 7 (22–25 Desember 2026)**
- **Konfigurasi Akses Jaringan** (`663f1b1`): Penambahan izin internet dan pengaktifan *cleartext traffic* pada Android Manifest.
- **Integrasi API Autentikasi** (`f7604b4`, `0b60aa0`, `c33666e`, `f0826fd`, `13fe421`): Pembuatan model autentikasi, `AuthApi`, `RetrofitClient`, dan `AuthRepository`, serta fungsi registrasi dan login di ViewModel.
- **Antarmuka & Navigasi** (`781caef`, `55626cf`, `7754ff6`, `ef49134`): Penambahan `SisaBisaViewModel`, Welcome, Login, dan Register Screen, serta navigasi aplikasi dan penghapusan tombol logout bawah.
- **Integrasi Manajemen Bahan Makanan** (`83dedf3`, `0037ea3`, `705b65f`, `e8a5d2b`, `4d32d5d`): Pembuatan API dan repository bahan, perluasan model `Ingredient`, perbaikan respons hapus, serta penghubungan dengan backend.
- **Penyempurnaan Antarmuka Stok** (`f243802`, `bdf56fc`, `762f45e`): Penambahan layar fitur utama, snackbar, konfirmasi hapus, dan pengelolaan pesan status.
- **Integrasi API Daftar Belanja** (`83c6130`, `ca4c1a4`, `0256ac7`): Pembuatan `ShoppingApi` dan `ShoppingRepository`, serta penghubungan daftar belanja dengan backend.

📅 **Minggu 8 (27–28 Desember 2026)**
- **Penyempurnaan Daftar Belanja** (`f45a507`, `34cc05c`, `ae8f78d`, `3406b96`): Penghubungan `ShoppingScreen` dengan backend, penambahan snackbar, konfirmasi hapus, checkbox tandai dibeli, dan efek coretan.
- **Integrasi Resep Favorit** (`98cb6f7`, `2837d72`, `07da1ba`, `d9bbbbf`): Pembuatan API, model, dan repository resep favorit, serta integrasinya pada layar resep, detail, dan favorit.
- **Integrasi TheMealDB** (`9855eea`, `3df442f`, `49ac3b8`, `ee0ea5a`, `9a20284`): Penambahan model, API, repository, dan instance Retrofit untuk resep, serta penghubungannya dengan ViewModel.
- **Penyesuaian Navigasi Resep** (`5dcbf07`, `3470b8f`): Perubahan ID detail resep menjadi `String` dan pengiriman ViewModel ke `RecipeDetailScreen`.
- **Pemulihan Sesi & Logout** (`3f13640`, `b469638`, `e5acac0`): Penyimpanan sesi dengan DataStore, pemulihan sesi saat aplikasi dibuka, dan penanganan logout.
- **Rekomendasi Resep** (`5d67456`, `96b391d`, `f65c36d`, `79cdf34`): Penambahan rekomendasi resep berdasarkan stok, gambar resep dengan Coil, dan *date picker* kedaluwarsa.
- **Pencarian Bahasa Indonesia** (`539793d`): Dukungan pencarian resep dengan kata kunci bahasa Indonesia sesuai daftar terjemahan.
- **Konfigurasi & Beranda** (`5ad7399`, `c0c3bbe`, `3095779`): Penambahan DataStore, Coil, *desugaring*, version catalog, dan pembaruan halaman beranda.
