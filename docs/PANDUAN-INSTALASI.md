# Panduan Instalasi

## Prasyarat

- Android Studio terbaru (atau Android SDK + JDK 17+)
- Android SDK Platform **API 37** (compileSdk/targetSdk) dan emulator/perangkat **Android 8.0+ (API 26)**
- Backend `0211_BazarSlot_API` berjalan (lihat `KONFIGURASI-SERVER.md`)

## Langkah Instalasi

1. **Buka project**

   Buka folder project `BazarSlot2` di Android Studio, atau dari terminal:

   ```powershell
   cd "D:\semester 5\PAM\ucp 3\BazarSlot2"
   ```

2. **Siapkan backend**

   Jalankan Apache + MySQL XAMPP dengan backend pada `http://localhost:1913/0211_BazarSlot_API/v1/`.
   Untuk emulator tidak perlu mengubah apa pun karena default `BuildConfig.BASE_URL` adalah `http://10.0.2.2:1913/0211_BazarSlot_API/v1/`.
   Untuk perangkat fisik gunakan `-Pbazarslot.baseUrl=http://<IP-komputer>:1913/0211_BazarSlot_API/v1/`.

3. **Build**

   ```powershell
   .\gradlew.bat assembleDebug
   ```

   Hasil: `app\build\outputs\apk\debug\app-debug.apk`.

4. **Pasang & jalankan**

   ```powershell
   .\gradlew.bat installDebug
   # atau
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

   Buka aplikasi **BazarSlot**.

5. **Masuk**

   | Peran | Email | Password |
   |---|---|---|
   | Admin | `admin@bazarslot.id` | `Admin#12345` |
   | Tenant | `tenant@bazarslot.id` | `Tenant#12345` |

## Struktur Gradle

- `gradle/libs.versions.toml`: versi plugin dan dependensi.
- `app/build.gradle.kts`: konfigurasi modul, `minSdk 26`, `targetSdk 37`, dan `bazarslotBaseUrl`.
- `local.properties`: lokasi Android SDK pada komputer pengembang (tidak di-commit).

## Pemecahan Masalah

- **"Tidak dapat terhubung ke server"**: pastikan backend berjalan pada port 1913 dan dapat dijangkau dari emulator/perangkat.
- **Gradle gagal**: pastikan JDK 17+ aktif dan Android SDK Platform 37 terpasang.
- **Login gagal sesudah impor ulang database**: gunakan akun demo dari `seed.sql`.
