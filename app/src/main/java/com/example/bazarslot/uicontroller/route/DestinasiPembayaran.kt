package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul pembayaran: daftar dan detail tagihan. */
object DestinasiBayar : DestinasiNavigasi {
    override val route = "bayar_list"
    override val judulRes = R.string.pembayaran
}

object DestinasiBayarDetail : DestinasiNavigasi {
    override val route = "bayar_detail"
    override val judulRes = R.string.detail_pembayaran
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}