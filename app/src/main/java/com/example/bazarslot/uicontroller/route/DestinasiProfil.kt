package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul profil dan menu pendukungnya. */
object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val judulRes = R.string.profil
}

object DestinasiProfilForm : DestinasiNavigasi {
    override val route = "profil_form"
    override val judulRes = R.string.ubah_profil
}

object DestinasiQris : DestinasiNavigasi {
    override val route = "qris"
    override val judulRes = R.string.kode_qris
}

object DestinasiAkun : DestinasiNavigasi {
    override val route = "akun_list"
    override val judulRes = R.string.kelola_akun
}

object DestinasiLaporan : DestinasiNavigasi {
    override val route = "laporan"
    override val judulRes = R.string.laporan_pendaftaran
}