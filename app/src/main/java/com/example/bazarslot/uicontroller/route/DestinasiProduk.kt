package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul produk: daftar, detail, dan form. */
object DestinasiProduk : DestinasiNavigasi {
    override val route = "produk_list"
    override val judulRes = R.string.produk
}

object DestinasiProdukDetail : DestinasiNavigasi {
    override val route = "produk_detail"
    override val judulRes = R.string.detail_produk
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}

object DestinasiProdukForm : DestinasiNavigasi {
    override val route = "produk_form?id={id}&pendaftaran_id={pendaftaranId}"
    override val judulRes = R.string.form_produk
    const val idArg = "id"
    const val pendaftaranIdArg = "pendaftaranId"

    fun buatRoute(id: Int = 0, pendaftaranId: Int = 0): String {
        val params = buildList {
            if (id > 0) add("id=$id")
            if (pendaftaranId > 0) add("pendaftaran_id=$pendaftaranId")
        }
        return if (params.isEmpty()) "produk_form" else "produk_form?${params.joinToString("&")}"
    }
}