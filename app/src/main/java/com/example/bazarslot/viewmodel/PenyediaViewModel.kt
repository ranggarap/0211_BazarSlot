package com.example.bazarslot.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bazarslot.repositori.AplikasiBazarSlot
import com.example.bazarslot.repositori.ContainerApp

/** Mengambil Application BazarSlot dari ekstra pembuatan ViewModel. */
fun CreationExtras.aplikasiBazarSlot(): AplikasiBazarSlot =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiBazarSlot

/**
 * Membuat ViewModel dengan dependensi dari [ContainerApp].
 * Contoh: `appViewModel { container -> AuthViewModel(container.repository, container.tokenStore) }`
 */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline creator: (ContainerApp) -> VM,
): VM {
    val app = LocalContext.current.applicationContext as AplikasiBazarSlot
    return viewModel(
        key = key,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = creator(app.container) as T
        },
    )
}
