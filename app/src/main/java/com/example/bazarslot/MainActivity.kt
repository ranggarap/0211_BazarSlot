package com.example.bazarslot

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.bazarslot.uicontroller.AppRoot
import com.example.bazarslot.ui.theme.BazarSlotTheme

class MainActivity : ComponentActivity() {

    private val izinJaringanLokal = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* Bila ditolak, aplikasi tetap mencoba endpoint lain yang tersedia. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mintaIzinJaringanLokalJikaPerlu()
        enableEdgeToEdge()
        setContent {
            BazarSlotTheme {
                AppRoot()
            }
        }
    }

    /**
     * Mulai Android 17 (API 37), akses ke alamat jaringan lokal seperti 10.0.2.2
     * memerlukan izin runtime ACCESS_LOCAL_NETWORK. Tanpa izin ini koneksi dari
     * aplikasi ke API XAMPP akan menggantung lalu gagal.
     */
    private fun mintaIzinJaringanLokalJikaPerlu() {
        if (Build.VERSION.SDK_INT < 37) return
        val izin = Manifest.permission.ACCESS_LOCAL_NETWORK
        if (ContextCompat.checkSelfPermission(this, izin) != PackageManager.PERMISSION_GRANTED) {
            izinJaringanLokal.launch(izin)
        }
    }
}
