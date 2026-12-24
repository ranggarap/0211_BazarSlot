# Alur Aplikasi

Aplikasi BazarSlot memiliki dua peran: **Admin** dan **Tenant**. Setelah login, pengguna diarahkan ke Beranda dengan bottom navigation 5 tab: Beranda, Event, Daftar, Bayar, dan Profil.

## Alur Umum

1. **Splash** (`splash`) memeriksa sesi tersimpan.
   - Sesi valid → Beranda.
   - Tidak ada sesi / sesi dicabut / akun nonaktif → Login.
2. **Login** (`login`) memakai email dan kata sandi. Respons menyimpan access token, refresh token, dan profil ke penyimpanan terenkripsi.
3. **Registrasi** (`register`) membuat akun Tenant baru, lalu kembali ke Login dengan email terisi.

## Alur Tenant

```text
Login → Beranda → Event → Detail Event → Grid Lapak → Detail Lapak
      → Form Pendaftaran → Daftar (status MENUNGGU)
      → [Admin menerima] → Bayar → Detail Pembayaran → pindai QRIS
      → unggah bukti → MENUNGGU_VERIFIKASI
      → [Admin menyetujui] → LUNAS → Dokumen → terbitkan PDF → pratinjau/bagikan
```

- **Daftar**: pendaftaran `MENUNGGU` dapat diubah atau dibatalkan; `DITOLAK` menampilkan alasan Admin.
- **Bayar**: tagihan dibuat otomatis saat pendaftaran diterima. Bukti yang ditolak dapat diunggah ulang.
- **Produk**: kelola produk pada pendaftaran yang sudah diterima.
- **Dokumen**: PDF gabungan bukti pembayaran & surat izin berjualan; dapat diterbitkan ulang tanpa mengganti nomor.
- **Profil**: ubah data akun/kata sandi, buka dokumen, produk, dan keluar.

## Alur Admin

```text
Login → Beranda → Event → tambah event → ubah status PUBLISHED
      → Lapak per event → tambah lapak
      → Daftar → verifikasi pendaftaran (Terima / Tolak + alasan)
      → Bayar → verifikasi bukti (LUNAS / DITOLAK)
      → Profil → QRIS / Kelola Akun / Laporan
```

- **Event**: CRUDS event beserta banner dan status `DRAFT`/`PUBLISHED`/`CLOSED`.
- **Lapak**: CRUDS lapak per blok; status `DIPESAN`/`DIBAYAR` diatur sistem.
- **Daftar**: menerima pendaftaran membuat tagihan `BELUM_BAYAR`; menolak mengembalikan lapak ke `TERSEDIA`.
- **Bayar**: verifikasi `LUNAS` mengubah lapak menjadi `DIBAYAR`; `DITOLAK` mempertahankan `DIPESAN`.
- **QRIS**: mengganti gambar QRIS aktif untuk tagihan berikutnya.
- **Kelola Akun**: mencari pengguna, mengubah peran/status, atau menonaktifkan akun.
- **Laporan**: memfilter pendaftaran per periode/status/event dan mengunduh PDF.

## Penanganan Sesi

- Setiap respons `401` memicu **satu kali** percobaan refresh token.
- Bila refresh berhasil, permintaan diulang otomatis.
- Bila gagal/dicabut, token lokal dihapus dan pengguna diarahkan ke Login dengan pesan "Sesi Anda telah berakhir".
- Logout selalu menghapus token lokal meskipun jaringan gagal.
