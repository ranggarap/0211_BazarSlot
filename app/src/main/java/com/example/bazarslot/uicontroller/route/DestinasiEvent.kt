package com.example.bazarslot.uicontroller.route

import com.example.bazarslot.R

/** Rute modul event: daftar, detail, dan form. */
object DestinasiEvent : DestinasiNavigasi {
    override val route = "event_list"
    override val judulRes = R.string.event
}

object DestinasiEventDetail : DestinasiNavigasi {
    override val route = "event_detail"
    override val judulRes = R.string.detail_event
    const val idArg = "id"
    val routeWithArgs = "$route/{$idArg}"

    fun buatRoute(id: Int) = "$route/$id"
}

object DestinasiEventForm : DestinasiNavigasi {
    override val route = "event_form?id={id}"
    override val judulRes = R.string.form_event
    const val idArg = "id"

    fun buatRoute(id: Int = 0) = if (id > 0) "event_form?id=$id" else "event_form"
}