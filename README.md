# Catatanku123 — Aplikasi Catatan Kuliah Cloud dengan Autentikasi JWT

Aplikasi mobile Android berbasis **Kotlin** dan **Jetpack Compose** untuk mencatat materi kuliah, tugas, dan ide secara *real-time* di cloud. Aplikasi ini dilengkapi sistem **Authentication** (Register & Login) serta **Authorization** berbasis **JWT (JSON Web Token)** sehingga setiap pengguna hanya dapat melihat, menambah, mengubah, dan menghapus catatannya sendiri.

- **Pengembang:** Mochamad Rakha Dwi Anugerah
- **Program Studi:** Teknik Informatika — Universitas Muhammadiyah Sidoarjo (UMSIDA)
- **Package Name:** `com.rakha.catatanku123`
- **Backend API:** `https://catatanku-backend-auth.vercel.app`

---

## Fitur Utama

1. **Authentication (Register, Login, & Sesi Persisten)**
   - Registrasi akun baru dan login menggunakan email serta password melalui Supabase Auth.
   - Penyimpanan token JWT secara lokal menggunakan **Jetpack DataStore (`AuthPreferences`)** sehingga pengguna tetap login meskipun aplikasi ditutup, dilengkapi tombol **Keluar (Logout)** untuk menghapus sesi.
2. **Authorization & Isolasi Data Per Pengguna**
   - Setiap permintaan ke endpoint `/catatan` menyertakan header `Authorization: Bearer <token>`.
   - Middleware `cekAuth` pada backend memverifikasi validitas token JWT dan memfilter data berdasarkan `user_id` pemilik akun.
3. **Operasi CRUD Cloud**
   - Tambah, baca, perbarui, dan hapus catatan lengkap dengan pilihan kategori (`Kuliah`, `Tugas`, `Ide`, `Pribadi`, `Umum`).
4. **Preferensi Lokal (DataStore)**
   - Pengaturan nama sapaan pengguna dan mode tampilan ringkas (sembunyikan/tampilkan isi catatan) tersimpan secara lokal via `PengaturanDataStore`.
5. **Antarmuka Warm Editorial**
   - Desain bertema kertas hangat (`PaperCream`, `SoftSand`, `Terracotta`, `InkBrown`) dengan animasi transisi dan *modal bottom sheet*.

---

## Arsitektur & Teknologi

### Aplikasi Android (`com.rakha.catatanku123`)
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Arsitektur:** MVVM (`CatatanViewModel`, `AuthViewModel`, `CatatanRepository`, `CatatanUiState`, `CatatanEvent`)
- **Networking:** Ktor Client Android `3.0.3` (`ContentNegotiation`, `kotlinx-serialization-json`)
- **Penyimpanan Lokal:** Jetpack DataStore Preferences

### Backend & Database
- **REST API:** Node.js & Express.js di-deploy pada **Vercel**
- **Autentikasi & Database:** **Supabase Auth** & **PostgreSQL** (tabel `public.catatan` dengan relasi foreign key `user_id` ke `auth.users`)

---

## Daftar Endpoint REST API

| Method | Endpoint | Akses | Keterangan |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Publik | Cek status server API |
| `POST` | `/register` | Publik | Mendaftarkan akun pengguna baru |
| `POST` | `/login` | Publik | Autentikasi pengguna dan menghasilkan token JWT |
| `GET` | `/catatan` | Bearer JWT | Mengambil seluruh catatan milik pengguna yang sedang login |
| `POST` | `/catatan` | Bearer JWT | Menyimpan catatan baru dengan `user_id` otomatis |
| `PUT` | `/catatan/:id` | Bearer JWT | Memperbarui catatan berdasarkan `id` dan kepemilikan `user_id` |
| `DELETE` | `/catatan/:id` | Bearer JWT | Menghapus catatan berdasarkan `id` dan kepemilikan `user_id` |

---

## Struktur Proyek

```text
app/src/main/java/com/rakha/catatanku123/
├── MainActivity.kt                  # Routing utama berbasis status token JWT
├── data/
│   ├── AuthModels.kt                # Model request & response JSON (Login/Register)
│   ├── AuthPreferences.kt           # Penyimpanan token JWT & profil sesi di DataStore
│   ├── Catatan.kt                   # Model data entitas catatan
│   ├── CatatanRepository.kt         # Komunikasi Ktor Client ke REST API Vercel
│   └── PengaturanDataStore.kt       # Penyimpanan preferensi tampilan lokal
└── ui/
    ├── AuthScreen.kt                # Antarmuka halaman Login & Register
    ├── AuthViewModel.kt             # Pengelola state autentikasi & logout
    ├── CatatanEvent.kt              # Definisi aksi/event pengguna pada layar utama
    ├── CatatanScreen.kt             # Antarmuka daftar catatan, preferensi, & form
    ├── CatatanUiState.kt            # State UI daftar catatan
    ├── CatatanViewModel.kt          # Pengelola state operasi CRUD catatan
    └── theme/                       # Konfigurasi warna, tipografi, dan tema Compose
```

---

## Cara Menjalankan Proyek

1. Clone repositori ini:
   ```bash
   git clone [https://github.com/RakhaRoderick/Catatan123.git](https://github.com/RakhaRoderick/Catatan123.git)
   ```
2. Buka proyek menggunakan **Android Studio** dan tunggu proses **Gradle Sync** selesai.
3. Pastikan emulator atau perangkat Android terhubung ke internet untuk berkomunikasi dengan backend Vercel (`https://catatanku-backend-auth.vercel.app`).
4. Jalankan aplikasi melalui tombol **Run (`Shift + F10`)**.

---

## Screenshot Demo

### 1. Register & Login Akun
|                 Halaman Register                  |                  Halaman Login                  |
|:-------------------------------------------------:|:-----------------------------------------------:|
| ![Dashboard Daftar](docs/Dashboard%20Daftar.jepg) | ![Dashboard Login](docs/Dashboard%20Login.jepg) |

### 2. Manajemen Catatan (Akun 1)
|                 Dashboard Utama                 |            Form Tambah Catatan            |                          Dashboard Setelah Menambah Catatan                           |
|:-----------------------------------------------:|:-----------------------------------------:|:-------------------------------------------------------------------------------------:|
| ![Dashboard Utama](docs/Dashboard%20Utama.jepg) | ![Form Catatan](docs/Form%20Catatan.jepg) | ![Dashboard After Menambahkan Note](docs/Dashboard%20After%20Menambahkan%20Note.jepg) |

### 3. Isolasi Data Antar-Akun (Akun 2)
|                           Login Akun 2                            |                      Dashboard Utama Akun 2                       |
|:-----------------------------------------------------------------:|:-----------------------------------------------------------------:|
| ![Dashboard Login Akun 2](docs/Dashboard%20Login%20Akun%202.jepg) | ![Dashboard Utama Akun 2](docs/Dashboard%20Utama%20Akun%202.jepg) |

### 4. Verifikasi Database & Keamanan Endpoint
| Database Akun 1 | Database Akun 2 | Proteksi Endpoint Tanpa JWT |
| :---: | :---: | :---: |
| ![DB Vercel Akun 1](docs/DB%20VERCEL%28akun%201%29.png) | ![DB Vercel Akun 2](docs/DB%20VERCEL%28akun%202%29.png) | ![API JWT Token](docs/API%20JWT%20TOKEN.png) |