package com.example.bazarslot.uicontroller.route

/** Kontrak setiap tujuan navigasi aplikasi BazarSlot. */
interface DestinasiNavigasi {
    /** Pola rute yang didaftarkan pada NavHost. */
    val route: String

    /** Judul layar (resource teks) untuk bilah judul. */
    val judulRes: Int
}
