# Pengujian

## Pengujian yang Sudah Dijalankan

| Jenis | Cara | Hasil |
|---|---|---|
| Build APK debug | `.\gradlew.bat assembleDebug` | Berhasil |
| Uji end-to-end API backend | `node tests/test_api.mjs` pada repository backend | 150/150 pemeriksaan lulus |
| Uji manual emulator | Login Admin/Tenant pada AVD `Pixel_5` dengan backend lokal | Alur login & navigasi berjalan |

## Uji End-to-End Backend

Skrip pada repository backend memeriksa antara lain:

- health, login, refresh, logout, dan penolakan token setelah logout;
- registrasi, validasi field, email duplikat;
- event: CRUD, status, filter per peran;
- lapak: CRUD, peta blok, transisi status;
- pendaftaran: daftar, ubah, verifikasi terima/tolak, batal, transaksi lapak;
- pembayaran: unggah bukti, tolak, unggah ulang, LUNAS → lapak `DIBAYAR`, unduh bukti;
- QRIS Admin dan penyalinan kode ke tagihan;
- produk: CRUD dan pembatasan hak akses;
- dokumen: generate, PDF, unggah salinan, terbit ulang (409/200), hapus;
- dashboard, laporan JSON/PDF;
- kelola akun: ubah peran, nonaktifkan, 409 akun sendiri, pencabutan sesi;
- profil, ganti kata sandi, dan pembatasan akses 401/403.

## Checklist Uji Manual Aplikasi

### Autentikasi
- [ ] Splash mengarah ke Login tanpa sesi dan ke Beranda dengan sesi tersimpan.
- [ ] Login salah menampilkan pesan error; login benar membuka Beranda.
- [ ] Registrasi berhasil mengisi email pada halaman Login.
- [ ] Logout kembali ke Login dan token lokal terhapus.

### Tenant
- [ ] Event hanya menampilkan status `PUBLISHED`.
- [ ] Grid lapak menampilkan blok dan status berwarna; filter biaya berfungsi.
- [ ] Pendaftaran lapak `TERSEDIA` berhasil; lapak menjadi `DIPESAN`.
- [ ] Pendaftaran `MENUNGGU` dapat diubah dan dibatalkan.
- [ ] Tagihan `BELUM_BAYAR` menampilkan QRIS + instruksi; bukti dapat diunggah (JPG/PNG/PDF ≤ 5 MB).
- [ ] Produk dapat ditambah/diubah/dihapus dengan gambar ≤ 3 MB.
- [ ] Dokumen dapat diterbitkan setelah `LUNAS`, dipratinjau, dibagikan, dan diterbitkan ulang.

### Admin
- [ ] Event dapat ditambah/diubah/dihapus, status berubah.
- [ ] Lapak dapat ditambah/diubah/dihapus per event.
- [ ] Verifikasi pendaftaran: Terima membuat tagihan; Tolak wajib alasan dan membebaskan lapak.
- [ ] Verifikasi pembayaran: LUNAS mengubah lapak menjadi `DIBAYAR`; Tolak mempertahankan `DIPESAN`.
- [ ] Gambar QRIS aktif dapat diganti.
- [ ] Kelola akun: cari, ubah peran/status, nonaktifkan (akun sendiri ditolak).
- [ ] Laporan dapat difilter dan diunduh sebagai PDF.

### Ketahanan
- [ ] Mematikan backend menampilkan pesan koneksi dan tombol Coba Lagi.
- [ ] Token kedaluwarsa/dicabut mengarahkan kembali ke Login.
- [ ] Rotasi layar dan kembali dari layar detail memuat ulang data.

## Pemeriksaan Kesesuaian Pedoman Project Akhir

| Pemeriksaan | Cara | Hasil |
|---|---|---|
| Jumlah commit repositori Android | `git rev-list --count HEAD` di folder `BazarSlot2` | 40 commit (syarat minimal 30), jeda 30 menit antar commit: 39 commit fokus folder `app/` + 1 commit file lainnya |
| Jumlah commit repositori backend | `git rev-list --count HEAD` di folder `bazarslot_api` | 32 commit (syarat minimal 30), riwayat terpisah dari Android |
| Publikasi GitHub | `git remote -v` dan `git ls-remote origin` | `ranggarap/0211_BazarSlot` (Android) dan `ranggarap/0211_API_BazarSlot` (backend), branch `main` |
| Tanpa Room | `gradle/libs.versions.toml` dan `app/build.gradle.kts` tidak memuat dependensi Room | Terpenuhi |
| Tanpa XML layout | Folder `app/src/main/res/layout` tidak ada; seluruh layar di `view/` berupa composable | Terpenuhi |
| Build APK debug | `.\gradlew.bat assembleDebug` | BUILD SUCCESSFUL |
| Uji API backend | `node tests/test_api.mjs` | 150/150 lulus |
