# API yang Digunakan

Aplikasi Android BazarSlot memakai REST API backend `0211_BazarSlot_API` (PHP + MySQL, SRS v2.1).

## Konfigurasi

- Base URL default: `http://10.0.2.2:1913/0211_BazarSlot_API/v1/` (emulator Android).
- Nilai berasal dari `BuildConfig.BASE_URL` yang diatur di `app/build.gradle.kts`.
- Override: `.\gradlew.bat assembleDebug -Pbazarslot.baseUrl=http://<host>:1913/0211_BazarSlot_API/v1/`.
- Autentikasi: `Authorization: Bearer <access_token>`.

## Bentuk Respons

```json
{
  "success": true,
  "message": "Pesan",
  "data": { },
  "meta": { "page": 1, "limit": 20, "total": 1, "total_pages": 1 }
}
```

Error: `{ "success": false, "message": "...", "errors": { "field": "..." } }`.

## Endpoint per Modul

### Autentikasi & Profil
| Metode | Endpoint | Fungsi |
|---|---|---|
| POST | `/auth/register` | Registrasi akun Tenant |
| POST | `/auth/login` | Login (access + refresh token) |
| POST | `/auth/refresh` | Perpanjang access token |
| POST | `/auth/logout` | Cabut sesi |
| GET / PUT | `/auth/me` | Lihat / ubah profil & kata sandi |

### Event & Lapak
| Metode | Endpoint | Fungsi |
|---|---|---|
| GET | `/events` | Daftar event (Tenant: hanya PUBLISHED) |
| GET | `/events/{id}` | Detail event |
| GET | `/events/{id}/lapak` | Lapak pada event |
| POST / PUT / PATCH / DELETE | `/events...` | CRUDS event + banner/status (Admin) |
| GET | `/lapak` | Daftar lapak (`event_id`, `status`, `blok`, `q`, `min_biaya`, `max_biaya`) |
| GET | `/lapak/peta` | Denah per blok |
| GET | `/lapak/{id}` | Detail lapak |
| POST / PUT / PATCH / DELETE | `/lapak...` | CRUDS lapak + status (Admin) |

### Pendaftaran, Pembayaran, QRIS
| Metode | Endpoint | Fungsi |
|---|---|---|
| GET / POST / PUT / DELETE | `/pendaftaran...` | Pendaftaran Tenant |
| PATCH | `/pendaftaran/{id}/verifikasi` | Terima / tolak (Admin) |
| GET | `/pendaftaran/{id}/dokumen` | Unduh dokumen pendukung |
| GET | `/pembayaran...` | Daftar / detail pembayaran |
| GET | `/pembayaran/{id}/qris` | QRIS + instruksi |
| GET | `/pembayaran/{id}/bukti` | Unduh bukti bayar |
| POST | `/pembayaran/{id}/bukti` | Unggah / ganti bukti |
| PATCH | `/pembayaran/{id}/verifikasi` | LUNAS / DITOLAK (Admin) |
| DELETE | `/pembayaran/{id}` | Batalkan sebelum LUNAS |
| GET / POST | `/qris` | Lihat / ganti gambar QRIS aktif (Admin) |

### Produk, Dokumen, Dashboard, Laporan, Pengguna
| Metode | Endpoint | Fungsi |
|---|---|---|
| GET / POST / PUT / DELETE | `/produk...` | CRUDS produk Tenant (Admin baca saja) |
| GET | `/dokumen` | Daftar dokumen |
| POST | `/dokumen/generate` | Terbitkan PDF gabungan |
| GET | `/dokumen/{id}` / `/dokumen/{id}/pdf` | Detail / unduh PDF |
| POST | `/dokumen/{id}/berkas` | Unggah salinan PDF dari aplikasi |
| PUT / DELETE | `/dokumen/{id}` | Terbit ulang / hapus |
| GET | `/dashboard/summary` | Ringkasan per peran |
| GET | `/laporan/pendaftaran` | Laporan JSON / PDF (Admin) |
| GET / PATCH / DELETE | `/users...` | Kelola akun (Admin) |
| GET | `/health` | Status API & database |

Koleksi Postman lengkap tersedia pada repository backend: `docs/BazarSlot_API.postman_collection.json`.
