# Panduan Kontribusi

Terima kasih telah tertarik untuk berkontribusi pada project BazarSlot.

## Alur Kontribusi

1. Buat branch baru dari `master`.
2. Lakukan perubahan dengan cakupan yang jelas.
3. Pastikan project berhasil di-build.
4. Buat commit dengan pesan yang deskriptif dalam bahasa Indonesia.
5. Ajukan pull request atau push sesuai kebutuhan.

## Penamaan Branch

Gunakan nama branch yang menggambarkan perubahan, contoh:

```text
fitur/halaman-verifikasi-pembayaran
perbaikan/validasi-form-pendaftaran
dokumentasi/panduan-instalasi
```

## Format Pesan Commit

Gunakan kalimat bahasa Indonesia yang menjelaskan perubahan, contoh:

```text
Menambahkan halaman verifikasi pembayaran Admin
Memperbaiki validasi input pada form pendaftaran lapak
Memperbarui dokumentasi endpoint API
```

## Sebelum Commit

Jalankan pemeriksaan berikut:

```bash
./gradlew assembleDebug
./gradlew lintDebug
```

## Aturan Umum

- Jangan meng-commit folder `build`, file konfigurasi lokal (`local.properties`), atau kredensial.
- Jaga konsistensi gaya kode Kotlin dan penamaan yang sudah ada (bahasa Indonesia untuk kelas fitur, `Dto` untuk model API).
- Semua layar baru harus memakai Jetpack Compose dan pola MVVM (`view` → `viewmodel` → `repositori` → `apiservice`).
- Perbarui dokumentasi di folder `docs` bila menambah fitur atau mengubah endpoint.
- Satu commit sebaiknya berisi satu perubahan yang fokus.
