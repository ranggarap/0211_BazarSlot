# Arsitektur Aplikasi

Project ini menggunakan pola MVVM (Model-View-ViewModel) dengan pemisahan tanggung jawab sebagai berikut.

## Lapisan Aplikasi

### Model

Berisi kelas data yang digunakan bersama antara lapisan jaringan, repository, dan tampilan.

- `modeldata/DataUmum.kt`: `ApiResponse<T>` dan `Meta` sesuai envelope API BazarSlot.
- `modeldata/DataAuth.kt`, `DataUser.kt`: data login/refresh dan profil pengguna.
- `modeldata/DataEvent.kt`, `DataLapak.kt`: event dan lapak (termasuk peta/denah per blok).
- `modeldata/DataPendaftaran.kt`, `DataPembayaran.kt`: pendaftaran dan pembayaran/QRIS.
- `modeldata/DataProduk.kt`, `DataDokumen.kt`: produk tenant dan dokumen PDF gabungan.
- `modeldata/DataDashboard.kt`, `DataLaporan.kt`: ringkasan dashboard dan laporan pendaftaran.

### View

Berisi composable Jetpack Compose untuk menampilkan antarmuka.

- `HalamanAuth.kt`: splash, login, dan registrasi.
- `HalamanHome.kt`: beranda/dashboard sesuai peran.
- `HalamanEvent.kt`, `HalamanLapak.kt`: daftar, detail, dan form event/lapak.
- `HalamanPendaftaran.kt`, `HalamanPembayaran.kt`: pendaftaran dan pembayaran QRIS.
- `HalamanProduk.kt`, `HalamanDokumen.kt`: produk dan dokumen PDF.
- `HalamanProfil.kt`: profil, ubah profil, QRIS, kelola akun, dan laporan.
- `KomponenBersama.kt`, `KomponenDaftar.kt`: komponen yang dipakai bersama.

### ViewModel

Menjembatani View dengan Repository dan menyimpan state yang dibutuhkan tampilan.

- `AuthViewModel`: login, registrasi, cek sesi, logout, profil.
- `HomeViewModel`: ringkasan dashboard.
- `EventViewModels`, `LapakViewModels`, `PendaftaranViewModels`, `PembayaranViewModels`, `ProdukViewModels`, `DokumenViewModels`, `ProfilViewModels`: satu ViewModel per layar (daftar, detail, form).
- `PenyediaViewModel`: helper `appViewModel { container -> ... }` untuk membuat ViewModel dengan dependensi dari `ContainerApp`.

### Repository

Menjadi perantara antara ViewModel dan layanan jaringan.

- `RepositoryBazarSlot`: seluruh operasi data (auth, event, lapak, pendaftaran, pembayaran, QRIS, produk, dokumen, dashboard, laporan, pengguna).
- `ApiResult`: hasil `Success`/`Error` beserta pesan, error validasi per field, dan kode HTTP.

### Layanan API

- `ServiceApiBazarSlot`: deklarasi endpoint Retrofit.
- `KonfigurasiApi`: instance Gson, OkHttp (interceptor token + `TokenAuthenticator`), dan Retrofit.
- `ContainerApp` / `DefaultContainerApp`: menyediakan repository, penyimpanan token, dan pembuat PDF.
- `AplikasiBazarSlot`: kelas Application yang menyimpan container dependency.

### Penyimpanan

- `TokenStore`: menyimpan access/refresh token terenkripsi AES-GCM dengan kunci Android Keystore.
- `PdfHelper`: menyusun PDF gabungan "BUKTI PEMBAYARAN & SURAT IZIN BERJUALAN" dan menyimpannya di `filesDir/dokumen`.

### Bantuan

- `FungsiBantuan.kt`: format rupiah/tanggal, pengambilan berkas, berbagi file melalui `FileProvider`.
- `SesiPengguna.kt`: `SessionManager` (pengguna aktif) dan `Messenger` (pesan Snackbar global).
- `res/values/strings.xml`: seluruh teks antarmuka; `res/values/dimens.xml`: ukuran spasi/padding yang dipakai bersama.

### Navigasi

- `PetaNavigasi.kt`: `AppRoot`, NavHost, dan bottom navigation 5 tab.
- `DestinasiNavigasi` beserta `DestinasiAuth`, `DestinasiHome`, `DestinasiEvent`, `DestinasiLapak`, `DestinasiPendaftaran`, `DestinasiPembayaran`, `DestinasiProduk`, `DestinasiDokumen`, `DestinasiProfil`: definisi rute.

## Alur Data

1. Composable meminta data melalui ViewModel.
2. ViewModel memanggil method pada `RepositoryBazarSlot`.
3. Repository memanggil `ServiceApiBazarSlot` menggunakan Retrofit.
4. Respons JSON diubah menjadi model pada `modeldata`.
5. ViewModel memperbarui state (`StateFlow`).
6. Compose melakukan rekomposisi dan menampilkan data terbaru.
