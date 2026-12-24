# 0211_BazarSlot

**Aplikasi Penyewaan Lapak Bazar Berbasis Android**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](#)
[![Bahasa](https://img.shields.io/badge/Bahasa-Kotlin-7F52FF?logo=kotlin&logoColor=white)](#)
[![Antarmuka](https://img.shields.io/badge/Antarmuka-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Arsitektur](https://img.shields.io/badge/Arsitektur-MVVM-1B7A43)](#)
[![SRS](https://img.shields.io/badge/SRS-v2.1-8B5E3C)](#-tentang-proyek)
[![API](https://img.shields.io/badge/API-0211__API__BazarSlot-777BB4?logo=php&logoColor=white)](https://github.com/ranggarap/0211_API_BazarSlot)
[![Status](https://img.shields.io/badge/Status-Selesai-1B7A43)](#-progress-mingguan-weekly-progress)

---

## 📖 Tentang Proyek

**BazarSlot** adalah aplikasi mobile untuk mengelola penyewaan lapak bazar —
event, lapak per blok, pendaftaran tenant, pembayaran QRIS, produk, dan dokumen izin
berjualan. Aplikasi ini digunakan oleh **Admin** untuk mengelola event, memverifikasi
pendaftaran dan pembayaran, mengatur QRIS, mengelola akun, serta melihat laporan; dan
oleh **Tenant** untuk mencari event, mendaftar lapak, membayar melalui QRIS, mengelola
produk, serta menerbitkan **dokumen PDF gabungan bukti pembayaran dan surat izin berjualan**.

Proyek ini merupakan **Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026**,
dibangun dengan **Kotlin + Jetpack Compose** dan arsitektur **MVVM**, terhubung ke **REST API**
dengan autentikasi **JWT** dan basis data **MySQL**.

| Keterangan | Isi |
|---|---|
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) 2026 |
| **Jenis** | Tugas Akademik — Project Akhir |
| **Repositori Mobile** | [`0211_BazarSlot`](https://github.com/ranggarap/0211_BazarSlot) — aplikasi Android (4 digit NIM terakhir + nama project) |
| **Repositori API** | [`0211_API_BazarSlot`](https://github.com/ranggarap/0211_API_BazarSlot) — REST API backend PHP 8.2 + MySQL (folder XAMPP `0211_BazarSlot_API`) |
| **Dokumen SRS** | SRS BazarSlot v2.1 (revisi 3 Des 2026) — 75 REQ, 25 rute, Tabel B.3 |
| **Dokumentasi** | Folder [`docs/`](docs/) — arsitektur, alur aplikasi, API, konfigurasi server, panduan instalasi, pengujian, struktur project |

> **Catatan:** proyek ini dipecah menjadi **dua repositori terpisah** sesuai pedoman —
> **Mobile** untuk aplikasi Android dan **API** untuk backend. Seluruh kode Android dan
> dokumentasi proyek berada di repositori Mobile; kode backend, skema basis data, koleksi
> Postman, dan pengujian API berada di repositori API. Nama folder XAMPP dan base URL tetap
> `0211_BazarSlot_API`.

---

## ✨ Fitur Utama

| No | Modul | Deskripsi | Status |
|----|-------|-----------|--------|
| 1 | **Autentikasi & Sesi** | Login, registrasi Tenant, Access Token (JWT) + Refresh Token, auto-refresh sekali saat `401`, logout (token lokal tetap dihapus meski jaringan gagal) | ✅ |
| 2 | **Otorisasi Berbasis Peran** | Dua peran **ADMIN** dan **TENANT**; menu, tombol, rute, dan hak akses endpoint berbeda per peran | ✅ |
| 3 | **Beranda / Dashboard** | Ringkasan statistik sesuai peran (Admin/Tenant) beserta pendaftaran terbaru | ✅ |
| 4 | **Event** | CRUDS event + unggah banner, ubah status `DRAFT` / `PUBLISHED` / `CLOSED`; Tenant hanya melihat event `PUBLISHED` | ✅ |
| 5 | **Lapak & Denah Blok** | CRUDS lapak + gambar, grid lapak per blok, denah referensi, filter biaya, status `TERSEDIA` / `DIPESAN` / `DIBAYAR` / `NONAKTIF` | ✅ |
| 6 | **Pendaftaran Tenant** | Daftar lapak + unggah dokumen pendukung, ubah/batal saat `MENUNGGU`; Admin menerima/menolak dengan alasan wajib | ✅ |
| 7 | **Pembayaran & QRIS** | Tagihan otomatis setelah pendaftaran diterima, QRIS aktif, unggah bukti JPG/PNG/PDF maks. 5 MB, verifikasi `LUNAS` / `DITOLAK` | ✅ |
| 8 | **Produk Tenant** | CRUDS produk + gambar maks. 3 MB; Admin hanya dapat membaca | ✅ |
| 9 | **Dokumen PDF Gabungan** | Menerbitkan **Bukti Pembayaran & Surat Izin Berjualan** setelah `LUNAS`, pratinjau PDF, bagikan, terbit ulang dengan nomor tetap, hapus salinan lokal | ✅ |
| 10 | **Kelola Akun Admin** | Cari pengguna, ubah peran/status aktif, nonaktifkan akun (akun sendiri ditolak `409`) | ✅ |
| 11 | **Laporan Pendaftaran** | Filter periode, status, dan event; ringkasan; unduh laporan PDF | ✅ |
| 12 | **Profil & Kata Sandi** | Lihat/ubah data diri dan usaha, ganti kata sandi, akses menu Dokumen/QRIS/Akun/Laporan, keluar | ✅ |
| 13 | **Koneksi API Otomatis** | Deteksi endpoint otomatis (`10.0.2.2`, fallback `127.0.0.1` / `localhost`), probe `/health`, retry, status koneksi live di layar Login, izin runtime `ACCESS_LOCAL_NETWORK` untuk Android 17 (SDK 37) | ✅ |
| 14 | **Penyimpanan Lokal & Berkas** | Token terenkripsi AES-256-GCM + Android Keystore, cache berkas unggahan, PDF lokal di `filesDir/dokumen`, berbagi berkas via `FileProvider` — **tanpa Room** | ✅ |

> **Keterangan status:** ✅ selesai · 🔄 sedang dikerjakan · ⏳ belum dimulai

### Cakupan CRUDS

Setiap modul data wajib memiliki kelima operasi **CRUDS** (Create, Read, Update, Delete, Search)
sesuai pedoman Bagian D butir 6.

| Modul | Create | Read / Search | Update | Delete | Peran |
|-------|--------|---------------|--------|--------|-------|
| Event | ✅ | ✅ | ✅ | ✅ | Admin penuh; Tenant baca (`PUBLISHED`) |
| Lapak & Denah | ✅ | ✅ | ✅ | ✅ | Admin penuh; Tenant baca & daftar |
| Pendaftaran | ✅ | ✅ | ✅ | ✅ | Tenant pemilik; Admin verifikasi/baca semua |
| Pembayaran | ✅ | ✅ | ✅ | ✅ | Tenant pemilik; Admin verifikasi |
| Produk | ✅ | ✅ | ✅ | ✅ | Tenant pemilik; Admin baca |
| Dokumen | ✅ | ✅ | ✅ | ✅ | Tenant pemilik; Admin lihat semua |
| Kelola Akun | ✅ | ✅ | ✅ | ✅ | Admin |

*(Tanda ✅ menandakan kebutuhan sudah **dispesifikasikan** pada SRS BazarSlot v2.1,
**dirancang** pada arsitektur dan kontrak API, serta **diimplementasikan** pada aplikasi
Android dan REST API.)*

---

## 🏗️ Arsitektur

Aplikasi menggunakan pola **MVVM** dengan pemisahan lapisan yang jelas. Tidak ada penyimpanan
lokal terstruktur (Room dilarang sesuai pedoman); penyimpanan lokal hanya berupa token
terenkripsi, cache berkas unggahan, dan **PDF gabungan**.

```mermaid
flowchart LR
    subgraph Android["📱 Android — Jetpack Compose"]
        V["Tampilan<br/>25 layar Compose"] --> VM["ViewModel<br/>StateFlow + UiState"]
        VM --> R["RepositoryBazarSlot"]
    end

    subgraph Jaringan["🌐 Jaringan"]
        RA["Retrofit + OkHttp<br/>KonfigurasiApi"]
        AI["AuthInterceptor +<br/>TokenAuthenticator"]
        RA --- AI
    end

    subgraph Peladen["🖥️ Backend — 0211_API_BazarSlot"]
        EX["REST API PHP 8.2"]
        DB[("MySQL bazarslot")]
        EX --> DB
    end

    subgraph Lokal["💾 Penyimpanan Lokal"]
        TS["TokenStore<br/>AES-GCM Keystore"]
        PDF["PDF gabungan<br/>filesDir/dokumen"]
    end

    R --> RA
    AI -->|"JSON / HTTP lokal"| EX
    VM -.-> TS
    VM -.->|"PDF"| PDF
```

### Alur Data

```
Antarmuka (Compose) → ViewModel (StateFlow<UiState>) → RepositoryBazarSlot → Retrofit → REST API → MySQL
                          ↑                                                            │
                          └──────────────────── respons JSON ──────────────────────────┘
```

**Prinsip yang diterapkan:**

- **Satu sumber kebenaran** di `ViewModel` melalui `StateFlow` + `UiState`
  (Memuat / Berhasil / Gagal / Kosong)
- **Repositori** sebagai satu-satunya pintu akses data (tidak ada pemanggilan API dari lapisan UI)
- **AuthInterceptor** menyisipkan `Authorization: Bearer <access_token>` secara otomatis
- **Alur refresh token**: respons `401` → refresh → ulangi permintaan sekali → jika gagal, logout
- **Navigation Compose** untuk seluruh perpindahan layar (25 rute, tanpa satu Activity per halaman)
  dengan bottom navigation 5 tab: Beranda, Event, Daftar, Bayar, Profil
- **Token tanpa Room**: disimpan di `SharedPreferences` terenkripsi **AES-256-GCM** dengan kunci
  di **Android Keystore** (`TokenStore`)
- **Koneksi tangguh**: `KonfigurasiApi` memilih endpoint aktif dari beberapa kandidat melalui
  probe `/health` paralel; login, registrasi, dan cek sesi mencoba ulang secara otomatis;
  layar Login menampilkan status koneksi live dan tersambung kembali begitu XAMPP dinyalakan
- **Resource UI**: seluruh teks UI di `res/values/strings.xml`, ukuran spasi/padding di
  `res/values/dimens.xml` (`stringResource` / `dimensionResource`)

---

## 🧰 Teknologi yang Digunakan

### Sisi Android

| Komponen | Teknologi |
|----------|-----------|
| Bahasa pemrograman | Kotlin 2.2.10 |
| Antarmuka | Jetpack Compose (BOM 2026.02.01) + Material 3 |
| Navigasi | Navigation Compose 2.8.5 (25 rute + bottom bar 5 tab) |
| Manajemen status | ViewModel + StateFlow + Coroutines 1.10.2 |
| Komunikasi jaringan | Retrofit 2.11 + OkHttp 4.12 + Gson 2.11 |
| Autentikasi | JWT (Access Token + Refresh Token), auto-refresh sekali saat `401` |
| Penyimpanan token | `SharedPreferences` terenkripsi AES-256-GCM + Android Keystore — **tanpa Room** |
| Berkas & PDF | `PdfDocument`, `PdfRenderer`, `FileProvider`, `ActivityResultContracts` |
| Resource UI | `res/values/strings.xml` (teks) dan `res/values/dimens.xml` (ukuran) |
| SDK & Build | `minSdk 26` (Android 8.0), `targetSdk`/`compileSdk 37`, AGP 9.4.1, Gradle Kotlin DSL |

### Sisi Backend

| Komponen | Teknologi |
|----------|-----------|
| Runtime | PHP 8.2 native + mysqli (XAMPP), tanpa framework dan tanpa Composer |
| Basis data | MySQL/MariaDB XAMPP — database `bazarslot`, 9 tabel |
| Autentikasi | JWT HS256 + refresh token acak (disimpan sebagai hash SHA-256), pencabutan sesi saat logout |
| Format data | REST + JSON `{ success, message, data, meta }` |
| Server | Apache XAMPP `Listen 1913`, `mod_rewrite`, folder `0211_BazarSlot_API` |
| Pengujian | Node.js 18+ (`tests/test_api.mjs`, 150 pemeriksaan) + koleksi Postman 63 request |

---

## 🗃️ Model Data

Sembilan entitas utama yang saling terhubung (rincian lengkap pada `sql/schema.sql` di
repositori backend `0211_API_BazarSlot`):

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : "memiliki"
    USERS ||--o{ PENDAFTARAN : "mengajukan"
    USERS ||--o{ PEMBAYARAN : "memverifikasi"
    USERS ||--o{ QRIS : "mengunggah"
    EVENTS ||--o{ LAPAK : "memiliki"
    EVENTS ||--o{ PENDAFTARAN : "menerima"
    LAPAK ||--o{ PENDAFTARAN : "didaftari"
    PENDAFTARAN ||--o| PEMBAYARAN : "menghasilkan"
    PENDAFTARAN ||--o{ PRODUK : "menjual"
    PEMBAYARAN ||--o| DOKUMEN : "menerbitkan"

    USERS {
        int id_user PK
        string nama
        string email
        enum role
        bool status_aktif
    }
    REFRESH_TOKENS {
        int id PK
        int id_user FK
        string token_hash
        datetime revoked_at
    }
    EVENTS {
        int id_event PK
        string nama_event
        date tgl_mulai
        date tgl_selesai
        string lokasi
        int kuota
        bigint biaya_sewa
        enum status
    }
    LAPAK {
        int id_lapak PK
        int id_event FK
        string kode_lapak
        string blok
        bigint biaya_sewa
        enum status
    }
    PENDAFTARAN {
        int id_pendaftaran PK
        int id_user FK
        int id_event FK
        int id_lapak FK
        string nama_usaha
        enum status
        text catatan_admin
    }
    PEMBAYARAN {
        int id_pembayaran PK
        int id_pendaftaran FK
        bigint jumlah
        string bukti_bayar
        enum status
        int verified_by FK
    }
    PRODUK {
        int id_produk PK
        int id_pendaftaran FK
        string nama_produk
        bigint harga
        int stok
    }
    DOKUMEN {
        int id_dokumen PK
        int id_pembayaran FK
        string nomor_dokumen
        enum jenis
        string file_path
        string konten_hash
    }
    QRIS {
        int id_qris PK
        string kode_qris
        string gambar
        bool aktif
        int updated_by FK
    }
```

**Aturan bisnis penting:**

- Tenant hanya melihat event `PUBLISHED` (filter status lain ditolak `403`); event yang pernah
  didaftari tetap dapat dilihat detailnya
- Pendaftaran lapak `TERSEDIA` mengunci lapak menjadi `DIPESAN`; penolakan pendaftaran wajib
  alasan dan mengembalikan lapak ke `TERSEDIA`; penerimaan membuat tagihan `BELUM_BAYAR` otomatis
- Verifikasi pembayaran `LUNAS` mengubah lapak menjadi `DIBAYAR`; `DITOLAK` mempertahankan
  lapak `DIPESAN`; unggah bukti setelah `LUNAS` ditolak `409`
- Dokumen hanya dapat diterbitkan setelah `LUNAS`; satu dokumen per pembayaran; terbit ulang
  mempertahankan nomor dokumen dan ditolak `409` bila data sumber tidak berubah (`konten_hash`)
- QRIS aktif disalin ke tagihan baru; layar pembayaran menampilkan gambar QRIS aktif terbaru
- Perubahan peran/status atau penonaktifan akun oleh Admin langsung mencabut seluruh sesi
  pengguna tersebut; Admin tidak dapat menonaktifkan akun sendiri (`409`)
- Status `DIPESAN` dan `DIBAYAR` diatur sistem; Admin hanya dapat mengubah status lapak secara
  manual antara `TERSEDIA` dan `NONAKTIF`

---

## 🔌 Ringkasan REST API

Kontrak lengkap (contoh permintaan/respons, kode status, dan koleksi Postman 63 request) tersedia
pada repositori backend `0211_API_BazarSlot`. Ringkasannya sebagai berikut.

| Grup | Endpoint | Keterangan |
|------|----------|------------|
| **Autentikasi & Profil** | `POST /v1/auth/register`<br/>`POST /v1/auth/login`<br/>`POST /v1/auth/refresh`<br/>`POST /v1/auth/logout`<br/>`GET/PUT /v1/auth/me` | Registrasi Tenant, login, perpanjang token, cabut sesi, lihat/ubah profil dan kata sandi |
| **Kelola Akun** | `GET /v1/users`<br/>`PATCH/DELETE /v1/users/{id}` | Cari pengguna, ubah peran/status, nonaktifkan akun (Admin) |
| **Event** | `GET/POST /v1/events`<br/>`GET/PUT/DELETE /v1/events/{id}`<br/>`PATCH /v1/events/{id}/status`<br/>`GET /v1/events/{id}/lapak` | CRUDS event, banner, status, dan lapak pada event |
| **Lapak** | `GET/POST /v1/lapak`<br/>`GET/PUT/DELETE /v1/lapak/{id}`<br/>`PATCH /v1/lapak/{id}/status`<br/>`GET /v1/lapak/peta` | CRUDS lapak, denah per blok, filter biaya/status, ubah status manual |
| **Pendaftaran** | `GET/POST /v1/pendaftaran`<br/>`GET/PUT/DELETE /v1/pendaftaran/{id}`<br/>`PATCH /v1/pendaftaran/{id}/verifikasi`<br/>`GET /v1/pendaftaran/{id}/dokumen` | Pendaftaran Tenant, verifikasi Admin (`DITERIMA`/`DITOLAK`), unduh dokumen pendukung |
| **Pembayaran & QRIS** | `GET/POST /v1/pembayaran`<br/>`GET/DELETE /v1/pembayaran/{id}`<br/>`GET /v1/pembayaran/{id}/qris`<br/>`GET/POST /v1/pembayaran/{id}/bukti`<br/>`PATCH /v1/pembayaran/{id}/verifikasi`<br/>`GET/POST /v1/qris` | Tagihan, QRIS, unggah/unduh bukti, verifikasi `LUNAS`/`DITOLAK`, QRIS aktif (Admin) |
| **Produk** | `GET/POST /v1/produk`<br/>`GET/PUT/DELETE /v1/produk/{id}` | CRUDS produk Tenant (gambar maks. 3 MB); Admin hanya baca |
| **Dokumen** | `GET /v1/dokumen`<br/>`POST /v1/dokumen/generate`<br/>`GET/DELETE /v1/dokumen/{id}`<br/>`GET /v1/dokumen/{id}/pdf`<br/>`POST /v1/dokumen/{id}/berkas`<br/>`PUT /v1/dokumen/{id}` | Terbitkan/terbit ulang PDF gabungan, unggah salinan, unduh PDF, hapus |
| **Dashboard** | `GET /v1/dashboard/summary` | Ringkasan berbeda untuk Admin dan Tenant |
| **Laporan** | `GET /v1/laporan/pendaftaran?from=&to=&status=&event_id=&format=json\|pdf` | Rekap pendaftaran per periode (Admin) |
| **Health** | `GET /v1/health` | Status API + koneksi database |

**Konvensi:** seluruh endpoint (kecuali autentikasi dan health) memerlukan header
`Authorization: Bearer <access_token>`. Respons berhasil menggunakan kode `2xx` dengan isi JSON
`{ "success": true, "message": "...", "data": ... }` (disertai `meta` untuk pagination),
sedangkan kegagalan menggunakan kode `4xx`/`5xx` dengan isi
`{ "success": false, "message": "...", "errors": ... }`. Pencarian memakai `?q=`, pagination
`?page=&limit=` (maks. `limit=100`), tanggal `YYYY-MM-DD`, dan nominal uang berupa bilangan
bulat rupiah. Aplikasi Android mengirim `POST` + `_method=PUT` untuk pembaruan multipart.

---

## 📁 Struktur Repositori

Proyek BazarSlot terdiri atas **dua repositori GitHub terpisah**:

| Repositori | Isi | Alamat |
|---|---|---|
| 📱 **Mobile** | Aplikasi Android (Jetpack Compose) dan dokumentasi proyek | [`0211_BazarSlot`](https://github.com/ranggarap/0211_BazarSlot) |
| 🖥️ **API** | REST API backend (PHP 8.2 + MySQL), skema, Postman, pengujian | [`0211_API_BazarSlot`](https://github.com/ranggarap/0211_API_BazarSlot) |

### 📱 Repositori Mobile — `0211_BazarSlot`

```text
0211_BazarSlot/
├── README.md
├── CONTRIBUTING.md
├── docs/
│   ├── ALUR-APLIKASI.md                 # Alur Admin, Tenant, dan penanganan sesi
│   ├── API.md                           # Endpoint yang dipakai aplikasi Android
│   ├── ARSITEKTUR.md                    # Lapisan MVVM dan alur data
│   ├── KONFIGURASI-SERVER.md            # Setup XAMPP, port 1913, dan base URL
│   ├── PANDUAN-INSTALASI.md             # Langkah build dan instalasi
│   ├── PENGUJIAN.md                     # Hasil pengujian dan checklist
│   └── STRUKTUR-PROJECT.md              # Struktur folder lengkap
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
└── app/                                 # 📱 Aplikasi Android
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/bazarslot/
        │   ├── MainActivity.kt          # Izin runtime local network + setContent
        │   ├── apiservice/              # ServiceApiBazarSlot, KonfigurasiApi
        │   ├── bantuan/                 # FungsiBantuan, SesiPengguna
        │   ├── modeldata/               # DTO respons API per modul
        │   ├── penyimpanan/             # TokenStore (AES-GCM), PdfHelper
        │   ├── repositori/              # ContainerApp, RepositoryBazarSlot
        │   ├── uicontroller/
        │   │   ├── PetaNavigasi.kt      # AppRoot, NavHost, bottom bar 5 tab
        │   │   └── route/               # DestinasiNavigasi + 9 grup rute
        │   ├── ui/theme/                # Color, Type, Theme (hijau Material 3)
        │   ├── view/                    # Halaman Auth, Home, Event, Lapak, Pendaftaran,
        │   │                            # Pembayaran, Produk, Dokumen, Profil, Komponen*
        │   └── viewmodel/               # ViewModel per modul + UiState
        └── res/
            ├── drawable/                # Ikon launcher
            ├── mipmap-*/                # Ikon aplikasi
            ├── values/                  # strings.xml, dimens.xml, colors, themes
            └── xml/                     # backup_rules, data_extraction_rules, file_paths
```

### 🖥️ Repositori API — `0211_API_BazarSlot`

Folder XAMPP: `C:\xampp\htdocs\0211_BazarSlot_API`

```text
0211_API_BazarSlot/
├── README.md
├── CHANGELOG.md
├── .htaccess                            # Options -Indexes, DirectoryIndex
├── index.php                            # Info API + daftar endpoint
├── koneks.php                           # Koneksi mysqli, JWT_SECRET, UPLOAD_DIR
├── helpers.php                          # CORS, JSON, validasi, DB, JWT, sesi, upload, PDF
├── docs/
│   └── BazarSlot_API.postman_collection.json   # Koleksi Postman 63 request
├── sql/
│   ├── schema.sql                       # 9 tabel + foreign key + database bazarslot
│   └── seed.sql                         # Akun demo, 2 event, 12 lapak
├── tests/
│   └── test_api.mjs                     # 150 pemeriksaan end-to-end (Node.js 18+)
├── uploads/                             # Dibuat otomatis saat unggah berkas
└── v1/
    ├── .htaccess                        # Routing REST + header Authorization
    ├── health.php
    ├── dashboard.php
    ├── laporan.php
    ├── users.php
    ├── qris.php
    ├── events.php
    ├── lapak.php
    ├── pendaftaran.php
    ├── pembayaran.php
    ├── produk.php
    ├── dokumen.php
    └── auth/
        ├── register.php
        ├── login.php
        ├── refresh.php
        ├── logout.php
        └── me.php
```

---

## 🚀 Cara Menjalankan

### Prasyarat

- **Android Studio** terbaru (JDK 17+, diuji dengan JDK 25)
- **Android SDK Platform 37** (`compileSdk`/`targetSdk 37`) dan perangkat/emulator **Android 8.0+ (API 26)**
- **XAMPP** (PHP 8.2 + Apache + MySQL/MariaDB)
- **Node.js 18+** (opsional, untuk menjalankan pengujian API)

### 1️⃣ Backend dan Basis Data

Backend berada di **repositori terpisah**:
[`0211_API_BazarSlot`](https://github.com/ranggarap/0211_API_BazarSlot)

```powershell
# Mengambil repositori API
git clone https://github.com/ranggarap/0211_API_BazarSlot.git
cd 0211_API_BazarSlot

# Salin ke htdocs XAMPP
Copy-Item -Recurse -Force . C:\xampp\htdocs\0211_BazarSlot_API

# Impor basis data (schema.sql membuat database bazarslot)
$api = 'C:\xampp\htdocs\0211_BazarSlot_API'
Get-Content "$api\sql\schema.sql" -Raw |
  & 'C:\xampp\mysql\bin\mysql.exe' -u root --default-character-set=utf8mb4
Get-Content "$api\sql\seed.sql" -Raw |
  & 'C:\xampp\mysql\bin\mysql.exe' -u root --default-character-set=utf8mb4
```

Tambahkan `Listen 1913` pada `C:\xampp\apache\conf\httpd.conf` (pastikan `rewrite_module`
aktif dan `AllowOverride All` untuk `htdocs`), lalu nyalakan **Apache** dan **MySQL** lewat
XAMPP Control Panel. Uji:

`GET http://localhost:1913/0211_BazarSlot_API/v1/health` → `{ "success": true, "data": { "database": "ok" } }`

Aplikasi Android akan otomatis tersambung ke API saat dibuka/login dan segera tersambung
kembali setelah XAMPP dinyalakan — tidak perlu menutup aplikasi.

### 2️⃣ Aplikasi Android

1. Buka folder proyek di Android Studio (atau jalankan lewat terminal).
2. Base URL diatur lewat `BuildConfig.BASE_URL` pada `app/build.gradle.kts`:
   - **Emulator (default)** → `http://10.0.2.2:1913/0211_BazarSlot_API/v1/`
   - **Perangkat fisik via jaringan** → `http://<IP-LAN-komputer>:1913/0211_BazarSlot_API/v1/` dengan
     `-Pbazarslot.baseUrl=...`
   - **Perangkat fisik via USB** → jalankan `adb reverse tcp:1913 tcp:1913`; aplikasi otomatis
     memakai fallback `127.0.0.1` bila `10.0.2.2` tidak terjangkau.
3. Sesuaikan port Apache bila tidak memakai `1913` (di mesin ini Apache memakai `Listen 1913`).
4. Lakukan sinkronisasi Gradle:

   ```powershell
   .\gradlew.bat assembleDebug
   # Hasil: app\build\outputs\apk\debug\app-debug.apk
   ```

5. Pasang dan jalankan:

   ```powershell
   .\gradlew.bat installDebug
   # atau
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

6. Saat pertama kali dibuka di **Android 17 (SDK 37)**, izinkan permintaan
   *“Allow BazarSlot to find, connect to, and determine the relative position of nearby devices?”*
   (`android.permission.ACCESS_LOCAL_NETWORK`) agar aplikasi dapat menjangkau `10.0.2.2`.
7. Login menggunakan akun awal dari `sql/seed.sql`:

| Peran | Email | Password |
|---|---|---|
| Admin | `admin@bazarslot.id` | `Admin#12345` |
| Tenant | `tenant@bazarslot.id` | `Tenant#12345` |

---

## 📊 Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **BazarSlot** berdasarkan riwayat pengembangan
pada [`0211_BazarSlot`](https://github.com/ranggarap/0211_BazarSlot) (Mobile) dan
[`0211_API_BazarSlot`](https://github.com/ranggarap/0211_API_BazarSlot) (API), mulai dari
analisis kebutuhan hingga publikasi repositori dan pengujian akhir.

### 📅 Minggu 1 (20 – 26 Nov 2026) — Analisis Kebutuhan & SRS Awal

- **Analisis kebutuhan BazarSlot**: identifikasi aktor **Admin** dan **Tenant**, alur
  event → lapak → pendaftaran → pembayaran → dokumen, serta perumusan requirement fungsional
  dan nonfungsional.
- **Perancangan arsitektur & basis data**: pola MVVM Android, kontrak REST API, relasi
  event–lapak–pendaftaran–pembayaran–dokumen, dan penyusunan draf SRS v1.0–v1.7.

### 📅 Minggu 2 (27 Nov – 03 Des 2026) — SRS v2.1 & Rancangan Backend

- **Finalisasi SRS BazarSlot v2.1** (3 Des 2026): 75 REQ, 25 rute, Tabel B.3 status;
  penambahan `qris`, `verified_at`, dan `deskripsi` pendaftaran.
- **Rancangan skema MySQL 9 tabel**: `users`, `refresh_tokens`, `events`, `lapak`,
  `pendaftaran`, `pembayaran`, `produk`, `dokumen`, `qris` beserta foreign key dan aturan
  transaksi lapak/pembayaran/dokumen.

### 📅 Minggu 3 (04 – 10 Des 2026) — Lapisan Data Android

- **Model & layanan API**: DTO `modeldata/*`, `ServiceApiBazarSlot`, `KonfigurasiApi`
  (OkHttp, interceptor token, auto-refresh `401`, endpoint aktif), dan `RepositoryBazarSlot`.
- **Penyimpanan & bantuan**: `TokenStore` (AES-256-GCM + Android Keystore), `PdfHelper`
  (PDF gabungan), `FungsiBantuan` (format Rupiah/tanggal, berkas), `SesiPengguna`, serta
  `ContainerApp` sebagai container dependensi.

### 📅 Minggu 4 (11 – 17 Des 2026) — UI, ViewModel & Modul Inti

- **Fondasi UI**: tema hijau Material 3, komponen bersama dan daftar, resource
  `strings.xml`/`dimens.xml`, manifest, serta kerangka pengujian.
- **ViewModel & layar**: Auth, Beranda, Event, Lapak, Pendaftaran, Pembayaran/QRIS,
  Produk, Dokumen PDF, Profil, Kelola Akun, dan Laporan; navigasi 25 rute dengan bottom
  navigation 5 tab (Beranda, Event, Daftar, Bayar, Profil).

### 📅 Minggu 5 (18 – 23 Des 2026) — Penyelesaian Modul, Backend & Pengujian

- **Backend lengkap**: helper dasar API, JWT/sesi, unggah berkas, PDF sederhana; endpoint
  auth, events, lapak, pendaftaran, pembayaran, QRIS, produk, dokumen, dashboard, laporan,
  dan users; seed data; koleksi Postman 63 request.
- **Pengujian & dokumentasi**: suite uji `tests/test_api.mjs` dengan **150 pemeriksaan
  end-to-end lulus** (23 Des 2026, PHP 8.2.12 + MariaDB 10.4 XAMPP); build APK debug;
  restrukturisasi paket Android (`apiservice`, `modeldata`, `repositori`, `uicontroller`,
  `view`, `viewmodel`) dan penyusunan dokumentasi `docs/` + `CONTRIBUTING.md`.

### 📅 Minggu 6 (24 – 30 Des 2026) — Publikasi Repositori & Perbaikan Koneksi

- **Inisialisasi repositori Git**:
  - `0211_BazarSlot` — **40 commit** di branch `main` (25 Des 2026, 02:30–22:00 WIB) dengan
    jeda 30 menit antar commit: **1 commit** untuk seluruh file di luar `app/` (Gradle,
    dokumentasi, README) dan **39 commit** yang hanya mengubah file di dalam `app/`.
  - `0211_API_BazarSlot` — **32 commit** di branch `main` (riwayat terpisah dari Android).
  - Kedua repositori dipublikasikan ke GitHub pada organisasi/akun `ranggarap`.
- **Rincian commit backend (32 commit)**: fondasi struktur & routing Apache; gitignore,
  editorconfig, normalisasi akhir baris; koneksi MySQL; helper CORS/JSON/input/pencarian,
  URL publik/database, JWT/sesi, unggah berkas/PDF; skema 9 tabel + data awal; endpoint
  health, registrasi, login, refresh token, logout, profil; events; lapak; pendaftaran;
  pembayaran; QRIS; produk; dokumen; dashboard; laporan; kelola akun; suite uji 150
  pemeriksaan; koleksi Postman 63 request; changelog; README; pembaruan tautan repo.
- **Rincian commit Android (40 commit)**: konfigurasi proyek/dokumentasi/README; konfigurasi
  modul app, manifest, resource tema/ikon/teks/dimens; tema hijau Material 3; model data
  per modul; fungsi bantuan & sesi; penyimpanan token AES-GCM; pembuat PDF gabungan; API
  service; konfigurasi OkHttp/refresh token/Retrofit; repositori; container dependensi;
  state & penyedia ViewModel; ViewModel tiap modul; komponen UI; layar Auth, Beranda, Event,
  Lapak, Pendaftaran, Pembayaran/QRIS, Produk, Dokumen PDF, Profil/Kelola Akun/Laporan;
  definisi rute & navigasi 25 rute; MainActivity.
- **Perbaikan koneksi API otomatis**: penambahan izin runtime `ACCESS_LOCAL_NETWORK` untuk
  Android 17 (SDK 37); deteksi endpoint otomatis dengan probe `/health` paralel dan fallback
  `127.0.0.1`/`localhost`; retry login, registrasi, dan cek sesi; status koneksi live di
  layar Login yang otomatis berubah begitu server XAMPP dinyalakan.
- **Verifikasi akhir**: login Admin/Tenant di emulator; skenario XAMPP mati → status
  “belum aktif”, XAMPP dinyalakan → otomatis “terhubung”; izin ditolak + `adb reverse`
  tetap berjalan via fallback `127.0.0.1`; APK debug final dan README diperbarui.

> **Keterangan:** ✅ selesai · ⏳ belum dimulai. Hash commit terbaru dapat dilihat pada
> riwayat masing-masing repositori GitHub.

---

## 🎨 Desain Antarmuka

Tema **hijau Material 3** — bersih, segar, dan konsisten untuk alur pengelolaan lapak bazar.

| Warna | Kode Hex | Penggunaan |
|-------|----------|------------|
| Hijau utama | `#1B7A43` | App bar, tombol primer, aksen aktif |
| Hijau gelap | `#115E32` | Kontainer gelap, elemen sekunder |
| Hijau muda | `#D5F0DD` | Kontainer badge dan aksen lembut |
| Latar | `#F6FAF7` | Latar halaman terang |
| Permukaan | `#FFFFFF` | Kartu, dialog, lembar |
| Kuning | `#FFF0CC` | Badge status menunggu |
| Biru | `#D9E8FF` | Badge status informasi |
| Merah | `#FFDAD6` | Badge status ditolak/galat |
| Abu-abu | `#E7EAE8` | Badge status netral/nonaktif |

Aplikasi memiliki **25 rute** Compose dengan bottom navigation 5 tab: Splash, Login,
Registrasi, Beranda, Daftar Event, Detail Event, Form Event, Grid Lapak, Detail Lapak,
Form Lapak, Daftar Pendaftaran, Detail Pendaftaran, Form Pendaftaran, Daftar Pembayaran,
Detail Pembayaran, Daftar Produk, Detail Produk, Form Produk, Daftar Dokumen, Detail
Dokumen (pratinjau PDF), Profil, Ubah Profil, Kode QRIS, Kelola Akun, dan Laporan
Pendaftaran. Seluruh layar berupa composable Material 3 dengan state memuat/kosong/gagal,
tombol Coba Lagi, Snackbar global, dialog konfirmasi, dan area sentuh minimal 48dp.

---

## 🗺️ Rencana Pengembangan

### 📄 Dokumen dan Desain

- [x] Analisis kebutuhan dan penyusunan SRS BazarSlot v2.1 (75 REQ, 25 rute, Tabel B.3)
- [x] Perancangan arsitektur MVVM dan model data 9 tabel
- [x] Kontrak REST API dan koleksi Postman 63 request
- [x] Dokumentasi proyek di folder `docs/`

### 🖥️ Repositori API — [`0211_API_BazarSlot`](https://github.com/ranggarap/0211_API_BazarSlot)

- [x] Skema MySQL 9 tabel + data awal
- [x] Autentikasi JWT (access + refresh token) dan pencabutan sesi
- [x] CRUDS Event, Lapak, Pendaftaran, Pembayaran, Produk, Dokumen, dan Pengguna
- [x] QRIS Admin, dashboard per peran, dan laporan PDF
- [x] Dokumen PDF gabungan dengan terbit ulang nomor tetap
- [x] Suite uji end-to-end 150 pemeriksaan (150/150 lulus)

### 📱 Repositori Mobile — [`0211_BazarSlot`](https://github.com/ranggarap/0211_BazarSlot)

- [x] Kerangka aplikasi: tema hijau, navigasi 25 rute, Retrofit, AuthInterceptor
- [x] Autentikasi JWT, auto-refresh 401, dan token AES-256-GCM + Keystore
- [x] Seluruh modul CRUDS dan layar Admin/Tenant + bottom navigation 5 tab
- [x] Dokumen PDF gabungan: terbit, pratinjau, bagikan, terbit ulang, hapus salinan lokal
- [x] Penyimpanan berkas & PDF tanpa Room
- [x] Koneksi API otomatis dan status live di layar Login
- [x] Build APK debug, pengujian emulator, dan publikasi repositori

---

## 📄 Lisensi dan Catatan Akademik

Proyek ini dibuat untuk keperluan **akademik** (Project Akhir PAM 2026) dan tidak untuk
distribusi komersial. Dokumen SRS, desain antarmuka, dan kode sumber merupakan karya
mahasiswa penulis.

**Rujukan pedoman:** *Pedoman Project Akhir Pengembangan Aplikasi Mobile 2026* —
Bagian C (ketentuan repositori), Bagian D (persyaratan minimal fitur), Bagian F (penilaian).

---

## 👤 Penulis

| Keterangan | Isi |
|---|---|
| **Nama** | Fadhilah Rangga |
| **NIM** | 20240140211 |
| **Kelas** | _\<diisi\>_ |
| **Program Studi** | _\<diisi\>_ |
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) 2026 |
| **Dosen Pengampu** | _\<diisi\>_ |
| **NIDN** | _\<diisi\>_ |

---

<p align="center">
  <sub>© 2026 — BazarSlot · Project Akhir Pengembangan Aplikasi Mobile</sub>
</p>
