package com.example.bazarslot.bantuan

import com.example.bazarslot.modeldata.UserDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Sumber kebenaran pengguna yang sedang login untuk seluruh layar. */
object SessionManager {
    private val _user = MutableStateFlow<UserDto?>(null)
    val user: StateFlow<UserDto?> = _user.asStateFlow()

    fun setUser(user: UserDto?) {
        _user.value = user
    }

    fun isAdmin(): Boolean = _user.value?.role == "ADMIN"
    fun isTenant(): Boolean = _user.value?.role == "TENANT"
}

/** Saluran pesan global; dikumpulkan root Scaffold dan ditampilkan sebagai Snackbar. */
object Messenger {
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 16)

    fun show(message: String) {
        if (message.isNotBlank()) messages.tryEmit(message)
    }
}
