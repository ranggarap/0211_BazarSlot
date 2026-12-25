package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul pendaftaran: daftar, detail, dan form. */
object DestinasiPendaftaran : DestinasiNavigasi {
    override val route = "pendaftaran_list"
    override val judulRes = R.string.daftar
}

object DestinasiPendaftaranDetail : DestinasiNavigasi {
    override val route = "pendaftaran_detail"
    override val judulRes = R.string.detail_pendaftaran
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}

object DestinasiPendaftaranForm : DestinasiNavigasi {
    override val route = "pendaftaran_form/{lapakId}?id={id}"
    override val judulRes = R.string.form_pendaftaran
    const val lapakIdArg = "lapakId"
    const val idArg = "id"

    fun buatRoute(lapakId: Int, id: Int = 0): String =
        if (id > 0) "pendaftaran_form/$lapakId?id=$id" else "pendaftaran_form/$lapakId"
}