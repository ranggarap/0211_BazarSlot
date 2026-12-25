package com.example.bazarslot.uicontroller.route

import android.net.Uri
import com.example.bazarslot.R


/** Rute autentikasi: splash, login, dan registrasi. */
object DestinasiSplash : DestinasiNavigasi {
    override val route = "splash"
    override val judulRes = R.string.bazarslot
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login?email={email}"
    override val judulRes = R.string.masuk
    const val emailArg = "email"

    /** Rute login; email diisi otomatis setelah registrasi bila tersedia. */
    fun buatRoute(email: String = ""): String =
        if (email.isBlank()) "login" else "login?email=${Uri.encode(email)}"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val judulRes = R.string.registrasi
}