package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.penyimpanan.TokenStore
import com.example.bazarslot.modeldata.UserDto
import com.example.bazarslot.apiservice.KonfigurasiApi
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.PESAN_KONEKSI_SERVER
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.isEmailValid
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class AuthViewModel(
    private val repo: RepositoryBazarSlot,
    private val tokenStore: TokenStore,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = false,
        val error: String? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        /** null = sedang memeriksa, true = API sehat, false = API belum dapat dijangkau. */
        val serverTerhubung: Boolean? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var jobPantauKoneksi: Job? = null

    fun clearError() {
        _state.update { it.copy(error = null, fieldErrors = emptyMap()) }
    }

    /**
     * Memantau ketersediaan API selama layar Login terbuka. Begitu XAMPP/API
     * dinyalakan, status otomatis berubah menjadi tersambung tanpa aksi pengguna.
     */
    fun pantauKoneksi() {
        if (jobPantauKoneksi?.isActive == true) return
        jobPantauKoneksi = viewModelScope.launch {
            var gagalBeruntun = 0
            while (isActive) {
                val sehat = KonfigurasiApi.sinkronkanEndpoint()
                if (sehat) {
                    gagalBeruntun = 0
                    _state.update { if (it.serverTerhubung == true) it else it.copy(serverTerhubung = true) }
                    delay(JEDA_PANTAU_TERHUBUNG_MS)
                } else {
                    gagalBeruntun++
                    // Jangan langsung menandai terputus bila sebelumnya tersambung;
                    // satu pemeriksaan bisa gagal sesaat saat perangkat sibuk.
                    val sebelumnya = _state.value.serverTerhubung
                    if (sebelumnya != true || gagalBeruntun >= MAKS_GAGAL_BERUNTUN) {
                        _state.update { if (it.serverTerhubung == false) it else it.copy(serverTerhubung = false) }
                    }
                    delay(JEDA_PANTAU_TERPUTUS_MS)
                }
            }
        }
    }

    private suspend fun tungguServerAktif(): Boolean {
        if (_state.value.serverTerhubung == true) return true
        var percobaan = 0
        while (percobaan < MAKS_PERCOBAAN_KONEKSI) {
            val sehat = KonfigurasiApi.sinkronkanEndpoint()
            _state.update { it.copy(serverTerhubung = sehat) }
            if (sehat) return true
            percobaan++
            if (percobaan < MAKS_PERCOBAAN_KONEKSI) delay(JEDA_COBA_SAMBUNG_MS)
        }
        return false
    }

    /** Memeriksa sesi tersimpan saat Splash. onResult true bila pengguna masih masuk. */
    fun checkSession(onResult: (Boolean) -> Unit) {
        if (!tokenStore.hasSession()) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            when (val result = repo.me()) {
                is ApiResult.Success -> {
                    persistUser(result.data)
                    onResult(true)
                }
                is ApiResult.Error -> {
                    // 401 (sesi dicabut/kedaluwarsa) atau 403 (akun dinonaktifkan): bersihkan sesi lokal.
                    if (result.code == 401 || result.code == 403 || !tokenStore.hasSession()) {
                        if (tokenStore.hasSession()) tokenStore.clear()
                        tokenStore.consumeSessionExpired()
                        SessionManager.setUser(null)
                        onResult(false)
                    } else {
                        // Gangguan jaringan: tetap lanjut dengan profil tersimpan bila ada.
                        onResult(SessionManager.user.value != null)
                    }
                }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val trimmedEmail = email.trim()
        val errors = mutableMapOf<String, String>()
        if (trimmedEmail.isEmpty()) errors["email"] = "Email wajib diisi."
        else if (!isEmailValid(trimmedEmail)) errors["email"] = "Format email tidak valid."
        if (password.isEmpty()) errors["password"] = "Kata sandi wajib diisi."
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, error = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, fieldErrors = emptyMap()) }
            if (!tungguServerAktif()) {
                _state.update { it.copy(loading = false, error = PESAN_KONEKSI_SERVER) }
                return@launch
            }
            when (val result = repo.login(trimmedEmail, password)) {
                is ApiResult.Success -> {
                    val data = result.data
                    tokenStore.saveSession(
                        data.access_token,
                        data.refresh_token,
                        KonfigurasiApi.gson.toJson(data.user),
                    )
                    SessionManager.setUser(data.user)
                    _state.update { it.copy(loading = false, serverTerhubung = true) }
                    Messenger.show("Selamat datang, ${data.user.nama}.")
                    onSuccess()
                }
                is ApiResult.Error -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            error = result.message,
                            fieldErrors = result.errors ?: emptyMap(),
                            serverTerhubung = if (result.code == 0) false else it.serverTerhubung,
                        )
                    }
                }
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        noHp: String,
        namaUsaha: String,
        onSuccess: (String) -> Unit,
    ) {
        val errors = mutableMapOf<String, String>()
        if (nama.isBlank()) errors["nama"] = "Nama wajib diisi."
        if (!isEmailValid(email)) errors["email"] = "Format email tidak valid."
        if (password.length < 8) errors["password"] = "Kata sandi minimal 8 karakter."
        if (noHp.isBlank()) errors["no_hp"] = "Nomor telepon wajib diisi."
        if (namaUsaha.isBlank()) errors["nama_usaha"] = "Nama usaha wajib diisi."
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, error = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, fieldErrors = emptyMap()) }
            if (!tungguServerAktif()) {
                _state.update { it.copy(loading = false, error = PESAN_KONEKSI_SERVER) }
                return@launch
            }
            when (val result = repo.register(nama.trim(), email.trim(), password, noHp.trim(), namaUsaha.trim())) {
                is ApiResult.Success -> {
                    _state.update { it.copy(loading = false) }
                    Messenger.show("Registrasi berhasil. Silakan masuk dengan akun baru Anda.")
                    onSuccess(email.trim())
                }
                is ApiResult.Error -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            error = result.message,
                            fieldErrors = result.errors ?: emptyMap(),
                            serverTerhubung = if (result.code == 0) false else it.serverTerhubung,
                        )
                    }
                }
            }
        }
    }

    /** Logout selalu menghapus token lokal meskipun jaringan gagal/lambat (REQ-9, REQ-10). */
    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            withTimeoutOrNull(LOGOUT_TIMEOUT_MS) {
                try {
                    repo.logout()
                } catch (_: Exception) {
                    // Diabaikan: token lokal tetap dihapus.
                }
            }
            clearLocalSession()
            _state.update { it.copy(loading = false) }
            Messenger.show("Anda telah keluar dari akun.")
            onDone()
        }
    }

    fun clearLocalSession() {
        tokenStore.clear()
        tokenStore.consumeSessionExpired()
        SessionManager.setUser(null)
    }

    fun refreshProfile(silent: Boolean = true) {
        if (!tokenStore.hasSession()) return
        viewModelScope.launch {
            when (val result = repo.me()) {
                is ApiResult.Success -> persistUser(result.data)
                is ApiResult.Error -> when {
                    // Akun dinonaktifkan atau sesi tidak berlaku lagi: akhiri sesi dan arahkan ke Login.
                    result.code == 401 || result.code == 403 -> {
                        tokenStore.clear()
                        SessionManager.setUser(null)
                        tokenStore.markSessionExpired()
                    }
                    !silent -> Messenger.show(result.message)
                }
            }
        }
    }

    private fun persistUser(user: UserDto) {
        SessionManager.setUser(user)
        tokenStore.saveUserJson(KonfigurasiApi.gson.toJson(user))
    }

    private companion object {
        const val LOGOUT_TIMEOUT_MS = 8_000L
        const val MAKS_PERCOBAAN_KONEKSI = 3
        const val MAKS_GAGAL_BERUNTUN = 2
        const val JEDA_COBA_SAMBUNG_MS = 1_000L
        const val JEDA_PANTAU_TERHUBUNG_MS = 5_000L
        const val JEDA_PANTAU_TERPUTUS_MS = 2_000L
    }
}
