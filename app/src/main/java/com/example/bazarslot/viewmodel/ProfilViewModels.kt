package com.example.bazarslot.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.penyimpanan.TokenStore
import com.example.bazarslot.modeldata.LaporanDto
import com.example.bazarslot.modeldata.UserDto
import com.example.bazarslot.apiservice.KonfigurasiApi
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.openLocalFile
import com.example.bazarslot.bantuan.shareLocalFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProfilViewModel(
    private val repo: RepositoryBazarSlot,
    private val tokenStore: TokenStore,
) : ViewModel() {

    data class FormState(
        val nama: String = "",
        val email: String = "",
        val role: String = "TENANT",
        val noHp: String = "",
        val namaUsaha: String = "",
        val passwordLama: String = "",
        val passwordBaru: String = "",
        val konfirmasiPassword: String = "",
        val saving: Boolean = false,
        val fieldErrors: Map<String, String> = emptyMap(),
        val generalError: String? = null,
    ) {
        val isTenant: Boolean get() = role == "TENANT"
    }

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun initFromUser() {
        if (_state.value.saving) return
        val user = SessionManager.user.value ?: return
        _state.update {
            it.copy(
                nama = user.nama,
                email = user.email,
                role = user.role,
                noHp = user.no_hp.orEmpty(),
                namaUsaha = user.nama_usaha.orEmpty(),
            )
        }
    }

    fun update(transform: (FormState) -> FormState) {
        _state.update { transform(it).copy(generalError = null) }
    }

    fun refresh() {
        viewModelScope.launch {
            when (val result = repo.me()) {
                is ApiResult.Success -> {
                    persistUser(result.data)
                    val user = result.data
                    _state.update {
                        it.copy(
                            nama = user.nama,
                            email = user.email,
                            role = user.role,
                            noHp = user.no_hp.orEmpty(),
                            namaUsaha = user.nama_usaha.orEmpty(),
                        )
                    }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving) return
        val errors = mutableMapOf<String, String>()
        if (s.nama.isBlank()) errors["nama"] = "Nama wajib diisi."
        if (s.isTenant && s.namaUsaha.isBlank()) errors["nama_usaha"] = "Nama usaha wajib diisi untuk Tenant."
        val gantiPassword = s.passwordBaru.isNotEmpty() || s.passwordLama.isNotEmpty() || s.konfirmasiPassword.isNotEmpty()
        if (gantiPassword) {
            if (s.passwordLama.isEmpty()) errors["password_lama"] = "Kata sandi lama wajib diisi untuk mengganti kata sandi."
            if (s.passwordBaru.length < 8) errors["password_baru"] = "Kata sandi baru minimal 8 karakter."
            if (s.passwordBaru != s.konfirmasiPassword) errors["konfirmasi_password"] = "Konfirmasi kata sandi tidak sama."
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, generalError = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, generalError = null, fieldErrors = emptyMap()) }
            val body = mutableMapOf<String, Any?>(
                "nama" to s.nama.trim(),
                "no_hp" to s.noHp.trim(),
            )
            if (s.isTenant) body["nama_usaha"] = s.namaUsaha.trim()
            if (gantiPassword) {
                body["password_lama"] = s.passwordLama
                body["password_baru"] = s.passwordBaru
            }
            when (val result = repo.updateMe(body)) {
                is ApiResult.Success -> {
                    persistUser(result.data)
                    _state.update {
                        it.copy(
                            saving = false,
                            passwordLama = "",
                            passwordBaru = "",
                            konfirmasiPassword = "",
                            nama = result.data.nama,
                            noHp = result.data.no_hp.orEmpty(),
                            namaUsaha = result.data.nama_usaha.orEmpty(),
                        )
                    }
                    Messenger.show(result.message ?: "Profil berhasil diperbarui.")
                    onSaved()
                }
                is ApiResult.Error -> {
                    _state.update {
                        it.copy(
                            saving = false,
                            generalError = result.message,
                            fieldErrors = result.errors ?: emptyMap(),
                        )
                    }
                    Messenger.show(result.message)
                }
            }
        }
    }

    private fun persistUser(user: UserDto) {
        SessionManager.setUser(user)
        tokenStore.saveUserJson(KonfigurasiApi.gson.toJson(user))
    }
}

class AkunViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val q: String = "",
        val role: String = "",
        val list: ListUiState<UserDto> = ListUiState(),
        val busyId: Int? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setQuery(value: String) = _state.update { it.copy(q = value) }

    fun setRole(value: String) {
        _state.update { it.copy(role = value) }
        load(reset = true)
    }

    fun load(reset: Boolean = true) {
        val current = _state.value
        val list = current.list
        if (!reset && (list.loadingMore || !list.hasMore)) return
        val targetPage = if (reset) 1 else list.page + 1
        viewModelScope.launch {
            _state.update {
                it.copy(
                    list = if (reset) it.list.copy(loading = true, error = null)
                    else it.list.copy(loadingMore = true),
                )
            }
            val result = repo.users(
                q = current.q.trim().ifEmpty { null },
                role = current.role.ifEmpty { null },
                page = targetPage,
            )
            when (result) {
                is ApiResult.Success -> _state.update { s ->
                    val items = if (reset) result.data else s.list.items + result.data
                    s.copy(
                        list = s.list.copy(
                            loading = false,
                            loadingMore = false,
                            items = items,
                            error = null,
                            page = targetPage,
                            totalPages = result.meta?.total_pages ?: 1,
                            total = result.meta?.total ?: items.size,
                        ),
                    )
                }
                is ApiResult.Error -> {
                    if (reset) {
                        _state.update { s ->
                            s.copy(list = s.list.copy(loading = false, loadingMore = false, items = emptyList(), error = result.message))
                        }
                    } else {
                        _state.update { s -> s.copy(list = s.list.copy(loadingMore = false)) }
                        Messenger.show(result.message)
                    }
                }
            }
        }
    }

    fun updateRole(target: UserDto, role: String) {
        if (_state.value.busyId != null) return
        viewModelScope.launch {
            _state.update { it.copy(busyId = target.id) }
            when (val result = repo.updateUser(target.id, mapOf("role" to role))) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show(result.message ?: "Peran akun berhasil diperbarui.")
                    load(reset = true)
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    fun setStatusAktif(target: UserDto, aktif: Int) {
        if (_state.value.busyId != null) return
        viewModelScope.launch {
            _state.update { it.copy(busyId = target.id) }
            when (val result = repo.updateUser(target.id, mapOf("status_aktif" to aktif))) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show(result.message ?: "Status akun berhasil diperbarui.")
                    load(reset = true)
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /** REQ-74: menonaktifkan akun tanpa menghapus riwayatnya. */
    fun nonaktifkan(target: UserDto) {
        if (_state.value.busyId != null) return
        viewModelScope.launch {
            _state.update { it.copy(busyId = target.id) }
            when (val result = repo.deactivateUser(target.id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show("Akun ${target.nama} berhasil dinonaktifkan. Sesi akun tersebut telah dicabut.")
                    load(reset = true)
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busyId = null) }
                    Messenger.show(result.message)
                }
            }
        }
    }
}

class LaporanViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val from: String = "",
        val to: String = "",
        val status: String = "",
        val loading: Boolean = true,
        val error: String? = null,
        val data: LaporanDto? = null,
        val downloading: Boolean = false,
        val pdfFile: File? = null,
    )

    private val _state = MutableStateFlow(UiState(from = defaultFrom(), to = defaultTo()))
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setFrom(value: String) = _state.update { it.copy(from = value) }
    fun setTo(value: String) = _state.update { it.copy(to = value) }
    fun setStatus(value: String) {
        _state.update { it.copy(status = value) }
        load()
    }

    fun load() {
        val s = _state.value
        if (s.from.isNotBlank() && s.to.isNotBlank() && s.from > s.to) {
            _state.update { it.copy(error = "Tanggal awal tidak boleh setelah tanggal akhir.", loading = false) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repo.laporan(
                from = s.from.ifBlank { null },
                to = s.to.ifBlank { null },
                status = s.status.ifBlank { null },
            )) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, error = null, data = result.data) }
                is ApiResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun unduhPdf(context: Context) {
        val s = _state.value
        if (s.downloading) return
        viewModelScope.launch {
            _state.update { it.copy(downloading = true) }
            when (val result = repo.laporanPdf(s.from.ifBlank { null }, s.to.ifBlank { null }, s.status.ifBlank { null })) {
                is ApiResult.Success -> {
                    try {
                        val dir = File(context.cacheDir, "laporan").apply { mkdirs() }
                        val file = File(dir, "laporan_pendaftaran_${s.from}_${s.to}.pdf")
                        file.writeBytes(result.data)
                        _state.update { it.copy(downloading = false, pdfFile = file) }
                        try {
                            openLocalFile(context, file, "application/pdf")
                        } catch (_: Exception) {
                            shareLocalFile(context, file, "application/pdf", "Bagikan laporan pendaftaran")
                        }
                    } catch (e: Exception) {
                        _state.update { it.copy(downloading = false) }
                        Messenger.show("Gagal menyimpan berkas laporan PDF.")
                    }
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(downloading = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    private fun defaultFrom(): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun defaultTo(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
}
