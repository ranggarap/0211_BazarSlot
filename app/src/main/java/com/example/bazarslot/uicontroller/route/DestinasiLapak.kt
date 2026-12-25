package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul lapak: grid per blok, detail, dan form. */
object DestinasiLapakGrid : DestinasiNavigasi {
    override val route = "lapak_grid"
    override val judulRes = R.string.daftar_lapak
    const val eventIdArg = "eventId"
    val routeWithArgs = "$route/{$eventIdArg}"

    fun buatRoute(eventId: Int) = "$route/$eventId"
}

object DestinasiLapakDetail : DestinasiNavigasi {
    override val route = "lapak_detail"
    override val judulRes = R.string.detail_lapak
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}

object DestinasiLapakForm : DestinasiNavigasi {
    override val route = "lapak_form?event_id={eventId}&id={id}"
    override val judulRes = R.string.form_lapak
    const val eventIdArg = "eventId"
    const val idArg = "id"

    fun buatRoute(eventId: Int = 0, id: Int = 0): String {
        val params = buildList {
            if (eventId > 0) add("event_id=$eventId")
            if (id > 0) add("id=$id")
        }
        return if (params.isEmpty()) "lapak_form" else "lapak_form?${params.joinToString("&")}"
    }
}