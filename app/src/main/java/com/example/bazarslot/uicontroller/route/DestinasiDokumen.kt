package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul dokumen: daftar dan detail (pratinjau PDF). */
object DestinasiDokumen : DestinasiNavigasi {
    override val route = "dokumen_list"
    override val judulRes = R.string.dokumen
}

object DestinasiDokumenDetail : DestinasiNavigasi {
    override val route = "dokumen_detail"
    override val judulRes = R.string.detail_dokumen
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}