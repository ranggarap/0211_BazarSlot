# Konfigurasi Server

Aplikasi Android membutuhkan backend BazarSlot yang berjalan. Panduan singkat:

## 1. Siapkan XAMPP

1. Pasang XAMPP (PHP 8.2+, MySQL/MariaDB) misalnya di `C:\xampp`.
2. Salin folder backend ke `C:\xampp\htdocs\0211_BazarSlot_API`.
3. Atur Apache agar mendengarkan port **1913** pada `C:\xampp\apache\conf\httpd.conf`:

   ```apache
   Listen 1913
   ```

   Pastikan juga `rewrite_module` aktif dan `AllowOverride All` untuk folder `htdocs`.
4. Jalankan **Apache** dan **MySQL** dari XAMPP Control Panel.

## 2. Impor Basis Data

```powershell
$api = 'C:\xampp\htdocs\0211_BazarSlot_API'
Get-Content "$api\sql\schema.sql" -Raw | & 'C:\xampp\mysql\bin\mysql.exe' -u root --default-character-set=utf8mb4
Get-Content "$api\sql\seed.sql"  -Raw | & 'C:\xampp\mysql\bin\mysql.exe' -u root --default-character-set=utf8mb4
```

Akun demo: `admin@bazarslot.id` / `Admin#12345` dan `tenant@bazarslot.id` / `Tenant#12345`.

## 3. Cek Server

Buka `http://localhost:1913/0211_BazarSlot_API/v1/health`; respons harus memuat `"database": "ok"`.

## 4. Hubungkan Aplikasi Android

Base URL diatur di `app/build.gradle.kts`:

| Lingkungan | Base URL |
|---|---|
| Emulator Android (default) | `http://10.0.2.2:1913/0211_BazarSlot_API/v1/` |
| Perangkat fisik | `http://<IP-komputer>:1913/0211_BazarSlot_API/v1/` |

`10.0.2.2` adalah alamat komputer host dari dalam emulator. Untuk perangkat fisik, sambungkan ke jaringan yang sama dan build dengan:

```powershell
.\gradlew.bat assembleDebug -Pbazarslot.baseUrl=http://192.168.1.10:1913/0211_BazarSlot_API/v1/
```

Koneksi HTTP polos diizinkan untuk pengembangan (`usesCleartextTraffic="true"`). Untuk produksi gunakan HTTPS.

## Catatan

- Bila Apache tidak dapat dijalankan pada port 1913, jalankan server PHP bawaan sebagai alternatif:
  `php -S 0.0.0.0:1913` dari folder induk `0211_BazarSlot_API`, atau ubah base URL aplikasi.
- Bila emulator tidak dapat menjangkau `10.0.2.2` (mis. routing emulator bermasalah), gunakan `adb reverse` lalu build dengan base URL localhost:

  ```powershell
  adb reverse tcp:1913 tcp:1913
  .\gradlew.bat assembleDebug -Pbazarslot.baseUrl=http://127.0.0.1:1913/0211_BazarSlot_API/v1/
  ```

  `adb reverse` meneruskan port 1913 perangkat ke port 1913 komputer, sehingga `127.0.0.1` di aplikasi menunjuk ke server PHP.
- Jangan lupa mengganti `JWT_SECRET` pada `koneks.php` sebelum deployment.
