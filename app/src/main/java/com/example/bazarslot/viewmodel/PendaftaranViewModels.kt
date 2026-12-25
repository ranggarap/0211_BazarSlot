package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.modeldata.LapakDto
import com.example.bazarslot.modeldata.PendaftaranDto
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.PickedFile
import com.example.bazarslot.bantuan.copyPickedToCache
import com.example.bazarslot.bantuan.validasiBerkas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PendaftaranListViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val q: String = "",
        val eventId: String = "",
        val status: String = "",
        val events: List<EventDto> = emptyList(),
        val list: ListUiState<PendaftaranDto> = ListUiState(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setQuery(value: String) = _state.update { it.copy(q = value) }

    fun setEventId(value: String) {
        _state.update { it.copy(eventId = value) }
        load(reset = true)
    }

    fun setStatus(value: String) {
        _state.update { it.copy(status = value) }
        load(reset = true)
    }

    fun loadEvents() {
        viewModelScope.launch {
            when (val result = repo.events(limit = 100)) {
                is ApiResult.Success -> _state.update { it.copy(events = result.data) }
                is ApiResult.Error -> Unit
            }
        }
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
            val result = repo.pendaftaran(
                q = current.q.trim().ifEmpty { null },
                eventId = current.eventId.toIntOrNull(),
                status = current.status.ifEmpty { null },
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
}

class PendaftaranDetailViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val item: PendaftaranDto? = null,
        val busy: Boolean = false,
        val downloading: Boolean = false,
        val localDokumen: java.io.File? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId = -1

    fun load(id: Int, clearLocal: Boolean = false) {
        loadedId = id
        viewModelScope.launch {
            if (clearLocal) {
                _state.update { it.copy(localDokumen = null) }
            }
            _state.update { it.copy(loading = it.item == null, error = null) }
            when (val result = repo.pendaftaranDetail(id)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, error = null, item = result.data) }
                is ApiResult.Error -> _state.update {
                    if (it.item == null) it.copy(loading = false, error = result.message)
                    else {
                        Messenger.show(result.message)
                        it.copy(loading = false)
                    }
                }
            }
        }
    }

    fun refresh() {
        if (loadedId > 0) load(loadedId)
    }

    fun verifikasi(status: String, catatan: String, onDone: () -> Unit) {
        val id = _state.value.item?.id_pendaftaran ?: return
        if (_state.value.busy) return
        if (status == "DITOLAK" && catatan.isBlank()) {
            Messenger.show("Alasan penolakan wajib diisi.")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.verifikasiPendaftaran(id, status, catatan.trim().ifEmpty { null })) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, item = result.data) }
                    Messenger.show(result.message ?: "Pendaftaran diverifikasi.")
                    onDone()
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _state.value.item?.id_pendaftaran ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.deletePendaftaran(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show("Pendaftaran berhasil dibatalkan.")
                    onDeleted()
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /** Mengunduh dokumen usaha melalui endpoint berotorisasi ke cache untuk dipratinjau. */
    fun unduhDokumen(context: android.content.Context) {
        val id = _state.value.item?.id_pendaftaran ?: return
        if (_state.value.downloading) return
        viewModelScope.launch {
            _state.update { it.copy(downloading = true) }
            when (val result = repo.pendaftaranDokumen(id)) {
                is ApiResult.Success -> {
                    val ext = _state.value.item?.dokumen?.substringAfterLast('.', "pdf")?.ifBlank { "pdf" } ?: "pdf"
                    val dir = java.io.File(context.cacheDir, "lampiran").apply { mkdirs() }
                    val file = java.io.File(dir, "pendaftaran_${id}.$ext")
                    file.writeBytes(result.data)
                    _state.update { it.copy(downloading = false, localDokumen = file) }
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(downloading = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }
}

class PendaftaranFormViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class FormState(
        val editId: Int = -1,
        val lapakId: Int = -1,
        val loading: Boolean = true,
        val saving: Boolean = false,
        val loadError: String? = null,
        val lapak: LapakDto? = null,
        val namaUsaha: String = "",
        val jenisUsaha: String = "",
        val deskripsi: String = "",
        val existingDokumenUrl: String? = null,
        val existingDokumenName: String? = null,
        val dokumenPicked: PickedFile? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val generalError: String? = null,
    ) {
        val isEdit: Boolean get() = editId > 0
    }

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun init(lapakId: Int, editId: Int) {
        if (_state.value.lapakId == lapakId && _state.value.editId == editId && !_state.value.loading) return
        _state.value = FormState(editId = editId, lapakId = lapakId, loading = true)
        viewModelScope.launch {
            val detailResult = if (editId > 0) repo.pendaftaranDetail(editId) else null
            if (detailResult is ApiResult.Error) {
                _state.update { it.copy(loading = false, loadError = detailResult.message) }
                return@launch
            }
            val existing = (detailResult as? ApiResult.Success)?.data
            val targetLapakId = existing?.id_lapak ?: lapakId
            val lapakResult = if (targetLapakId > 0) repo.lapakDetail(targetLapakId) else null
            val lapak = (lapakResult as? ApiResult.Success)?.data
            _state.update {
                it.copy(
                    loading = false,
                    loadError = if (lapak == null && (lapakResult as? ApiResult.Error) != null) {
                        (lapakResult as ApiResult.Error).message
                    } else null,
                    lapak = lapak,
                    namaUsaha = existing?.nama_usaha ?: it.namaUsaha,
                    jenisUsaha = existing?.jenis_usaha ?: it.jenisUsaha,
                    deskripsi = existing?.deskripsi ?: it.deskripsi,
                    existingDokumenUrl = existing?.dokumen_url,
                    existingDokumenName = existing?.dokumen?.substringAfterLast('/'),
                )
            }
        }
    }

    fun update(transform: (FormState) -> FormState) {
        _state.update { transform(it).copy(generalError = null) }
    }

    fun onDokumenPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png", "pdf"), 5)
        if (error != null) {
            _state.update { it.copy(fieldErrors = it.fieldErrors + ("dokumen" to error)) }
        } else {
            _state.update { it.copy(dokumenPicked = picked, fieldErrors = it.fieldErrors - "dokumen") }
        }
    }

    fun save(context: android.content.Context, onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving) return
        val errors = mutableMapOf<String, String>()
        if (s.namaUsaha.isBlank()) errors["nama_usaha"] = "Nama usaha wajib diisi."
        if (s.jenisUsaha.isBlank()) errors["jenis_usaha"] = "Jenis usaha wajib diisi."
        if (!s.isEdit && s.dokumenPicked == null) {
            errors["dokumen"] = "Dokumen pendukung wajib diunggah."
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, generalError = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, generalError = null, fieldErrors = emptyMap()) }
            val file = s.dokumenPicked?.let {
                try {
                    copyPickedToCache(context, it)
                } catch (e: Exception) {
                    Messenger.show("Gagal membaca berkas dokumen.")
                    null
                }
            }
            val fields = mutableMapOf(
                "nama_usaha" to s.namaUsaha.trim(),
                "jenis_usaha" to s.jenisUsaha.trim(),
                "deskripsi" to s.deskripsi.trim(),
            )
            val result = if (s.isEdit) {
                repo.updatePendaftaran(s.editId, fields, file, s.dokumenPicked?.mime)
            } else {
                fields["id_lapak"] = s.lapakId.toString()
                repo.createPendaftaran(fields, file, s.dokumenPicked?.mime)
            }
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    Messenger.show(result.message ?: if (s.isEdit) "Pendaftaran berhasil diperbarui." else "Pendaftaran berhasil dikirim.")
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
}
