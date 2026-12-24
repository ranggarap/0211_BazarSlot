# Struktur Project

Berikut struktur utama project Android BazarSlot pada repository ini.

```text
BazarSlot2/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/bazarslot/
│       │   ├── MainActivity.kt
│       │   ├── apiservice/
│       │   │   ├── ServiceApiBazarSlot.kt      # deklarasi endpoint Retrofit
│       │   │   └── KonfigurasiApi.kt           # OkHttp, interceptor token, auto-refresh 401, Retrofit
│       │   ├── modeldata/
│       │   │   ├── DataUmum.kt                 # ApiResponse, Meta
│       │   │   ├── DataAuth.kt                 # LoginData, RefreshData
│       │   │   ├── DataUser.kt
│       │   │   ├── DataEvent.kt
│       │   │   ├── DataLapak.kt                # LapakDto, PetaData, PetaBlok, PetaLapakItem
│       │   │   ├── DataPendaftaran.kt
│       │   │   ├── DataPembayaran.kt           # PembayaranDto, QrisPembayaranDto, QrisDto
│       │   │   ├── DataProduk.kt
│       │   │   ├── DataDokumen.kt
│       │   │   ├── DataDashboard.kt
│       │   │   └── DataLaporan.kt
│       │   ├── penyimpanan/
│       │   │   ├── TokenStore.kt               # token AES-GCM + Android Keystore
│       │   │   └── PdfHelper.kt                # PDF gabungan bukti bayar & surat izin
│       │   ├── repositori/
│       │   │   ├── ContainerApp.kt             # ContainerApp, DefaultContainerApp, AplikasiBazarSlot
│       │   │   └── RepositoryBazarSlot.kt      # ApiResult + pemanggilan API & pemetaan error
│       │   ├── uicontroller/
│       │   │   ├── PetaNavigasi.kt             # AppRoot, NavHost, bottom navigation
│       │   │   └── route/
│       │   │       ├── DestinasiNavigasi.kt    # kontrak destinasi
│       │   │       ├── DestinasiAuth.kt
│       │   │       ├── DestinasiHome.kt
│       │   │       ├── DestinasiEvent.kt
│       │   │       ├── DestinasiLapak.kt
│       │   │       ├── DestinasiPendaftaran.kt
│       │   │       ├── DestinasiPembayaran.kt
│       │   │       ├── DestinasiProduk.kt
│       │   │       ├── DestinasiDokumen.kt
│       │   │       └── DestinasiProfil.kt
│       │   ├── view/
│       │   │   ├── HalamanAuth.kt              # splash, login, registrasi
│       │   │   ├── HalamanHome.kt              # dashboard per peran
│       │   │   ├── HalamanEvent.kt
│       │   │   ├── HalamanLapak.kt
│       │   │   ├── HalamanPendaftaran.kt
│       │   │   ├── HalamanPembayaran.kt
│       │   │   ├── HalamanProduk.kt
│       │   │   ├── HalamanDokumen.kt
│       │   │   ├── HalamanProfil.kt            # profil, QRIS, kelola akun, laporan
│       │   │   ├── KomponenBersama.kt          # scaffold, dialog, badge status, pemilih berkas
│       │   │   └── KomponenDaftar.kt           # kartu daftar, state kosong/gagal, gambar lokal
│       │   ├── viewmodel/
│       │   │   ├── AuthViewModel.kt
│       │   │   ├── HomeViewModel.kt
│       │   │   ├── EventViewModels.kt
│       │   │   ├── LapakViewModels.kt
│       │   │   ├── PendaftaranViewModels.kt
│       │   │   ├── PembayaranViewModels.kt
│       │   │   ├── ProdukViewModels.kt
│       │   │   ├── DokumenViewModels.kt
│       │   │   ├── ProfilViewModels.kt
│       │   │   ├── PenyediaViewModel.kt        # appViewModel + dependensi dari ContainerApp
│       │   │   └── UiState.kt
│       │   ├── bantuan/
│       │   │   ├── FungsiBantuan.kt            # format rupiah/tanggal, berkas, berbagi file
│       │   │   └── SesiPengguna.kt             # SessionManager, Messenger
│       │   └── ui/theme/
│       │       ├── Color.kt
│       │       ├── Theme.kt
│       │       └── Type.kt
│       └── res/
│           ├── drawable/
│           ├── mipmap-*/
│           ├── values/                        # strings.xml (teks UI), dimens.xml (ukuran), colors, themes
│           └── xml/                           # backup rules, FileProvider paths
├── docs/
│   ├── ALUR-APLIKASI.md
│   ├── API.md
│   ├── ARSITEKTUR.md
│   ├── KONFIGURASI-SERVER.md
│   ├── PANDUAN-INSTALASI.md
│   ├── PENGUJIAN.md
│   └── STRUKTUR-PROJECT.md
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── CONTRIBUTING.md
└── README.md
```

## Keterangan Folder

- `app`: modul utama aplikasi Android.
- `apiservice`: deklarasi endpoint Retrofit dan konfigurasi jaringan (OkHttp, interceptor token, refresh 401).
- `modeldata`: model data (DTO) yang dipakai lintas lapisan.
- `penyimpanan`: penyimpanan lokal token terenkripsi dan pembuat dokumen PDF.
- `repositori`: implementasi akses data dan dependency container.
- `uicontroller`: konfigurasi navigasi dan definisi rute.
- `view`: seluruh layar dan komponen Jetpack Compose.
- `viewmodel`: pengelola state dan logika presentasi.
- `bantuan`: fungsi bantu umum dan sesi pengguna global.
- `ui/theme`: konfigurasi tema Material 3.
- `res`: resource ikon, warna, string, dan konfigurasi XML.
- `docs`: dokumentasi project.
