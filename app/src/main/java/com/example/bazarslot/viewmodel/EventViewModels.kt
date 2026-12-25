package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.PickedFile
import com.example.bazarslot.bantuan.validasiBerkas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EventListViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class FilterState(
        val q: String = "",
        val status: String = "",
        val tanggal: String = "",
        val list: ListUiState<EventDto> = ListUiState(),
    )

    private val _state = MutableStateFlow(FilterState())
    val state: StateFlow<FilterState> = _state.asStateFlow()

    fun setQuery(value: String) = _state.update { it.copy(q = value) }

    fun setStatus(value: String) {
        _state.update { it.copy(status = value) }
        load(reset = true)
    }

    fun setTanggal(value: String) {
        _state.update { it.copy(tanggal = value) }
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
            val result = repo.events(
                q = current.q.trim().ifEmpty { null },
                status = current.status.ifEmpty { null },
                tanggal = current.tanggal.ifEmpty { null },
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

class EventDetailViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val event: EventDto? = null,
        val busy: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId: Int = -1

    fun load(id: Int) {
        loadedId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repo.event(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, error = null, event = result.data)
                }
                is ApiResult.Error -> _state.update {
                    it.copy(loading = false, error = result.message)
                }
            }
        }
    }

    fun refresh() {
        if (loadedId > 0) load(loadedId)
    }

    fun updateStatus(status: String) {
        val id = _state.value.event?.id_event ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.updateEventStatus(id, status)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, event = result.data) }
                    Messenger.show(result.message ?: "Status event diperbarui.")
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _state.value.event?.id_event ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.deleteEvent(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show("Event berhasil dihapus.")
                    onDeleted()
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }
}

class EventFormViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class FormState(
        val editId: Int = -1,
        val loading: Boolean = true,
        val saving: Boolean = false,
        val loadError: String? = null,
        val namaEvent: String = "",
        val deskripsi: String = "",
        val tglMulai: String = "",
        val tglSelesai: String = "",
        val lokasi: String = "",
        val kuota: String = "",
        val biayaSewa: String = "",
        val status: String = "DRAFT",
        val bannerUrl: String? = null,
        val bannerPicked: PickedFile? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val generalError: String? = null,
    ) {
        val isEdit: Boolean get() = editId > 0
    }

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun init(editId: Int) {
        if (editId <= 0) {
            _state.value = FormState(editId = -1, loading = false)
            return
        }
        if (_state.value.editId == editId && !_state.value.loading) return
        _state.value = FormState(editId = editId, loading = true)
        viewModelScope.launch {
            when (val result = repo.event(editId)) {
                is ApiResult.Success -> {
                    val e = result.data
                    _state.update {
                        it.copy(
                            loading = false,
                            loadError = null,
                            namaEvent = e.nama_event,
                            deskripsi = e.deskripsi.orEmpty(),
                            tglMulai = e.tgl_mulai,
                            tglSelesai = e.tgl_selesai,
                            lokasi = e.lokasi,
                            kuota = e.kuota.toString(),
                            biayaSewa = e.biaya_sewa.toString(),
                            status = e.status,
                            bannerUrl = e.banner_url,
                        )
                    }
                }
                is ApiResult.Error -> _state.update { it.copy(loading = false, loadError = result.message) }
            }
        }
    }

    fun update(transform: (FormState) -> FormState) {
        _state.update { transform(it).copy(generalError = null) }
    }

    fun onBannerPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png"), 5)
        if (error != null) {
            _state.update { it.copy(fieldErrors = it.fieldErrors + ("banner" to error)) }
        } else {
            _state.update {
                it.copy(bannerPicked = picked, fieldErrors = it.fieldErrors - "banner")
            }
        }
    }

    fun save(context: android.content.Context, onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving) return
        val errors = mutableMapOf<String, String>()
        if (s.namaEvent.isBlank()) errors["nama_event"] = "Nama event wajib diisi."
        if (s.tglMulai.isBlank()) errors["tgl_mulai"] = "Tanggal mulai wajib diisi."
        if (s.tglSelesai.isBlank()) errors["tgl_selesai"] = "Tanggal selesai wajib diisi."
        if (s.tglMulai.isNotBlank() && s.tglSelesai.isNotBlank() && s.tglSelesai < s.tglMulai) {
            errors["tgl_selesai"] = "Tanggal selesai tidak boleh sebelum tanggal mulai."
        }
        if (s.lokasi.isBlank()) errors["lokasi"] = "Lokasi wajib diisi."
        val kuota = s.kuota.toIntOrNull()
        if (kuota == null || kuota < 1) errors["kuota"] = "Kuota minimal 1 lapak."
        val biaya = s.biayaSewa.toIntOrNull()
        if (biaya == null || biaya < 0) errors["biaya_sewa"] = "Biaya sewa harus bilangan bulat tidak negatif."
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, generalError = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, generalError = null, fieldErrors = emptyMap()) }
            val file = s.bannerPicked?.let {
                try {
                    com.example.bazarslot.bantuan.copyPickedToCache(context, it)
                } catch (e: Exception) {
                    Messenger.show("Gagal membaca berkas banner.")
                    null
                }
            }
            val fields = mapOf(
                "nama_event" to s.namaEvent.trim(),
                "deskripsi" to s.deskripsi.trim(),
                "tgl_mulai" to s.tglMulai,
                "tgl_selesai" to s.tglSelesai,
                "lokasi" to s.lokasi.trim(),
                "kuota" to kuota.toString(),
                "biaya_sewa" to biaya.toString(),
                "status" to s.status,
            )
            val result = if (s.isEdit) {
                repo.updateEvent(s.editId, fields, file, s.bannerPicked?.mime)
            } else {
                repo.createEvent(fields, file, s.bannerPicked?.mime)
            }
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    Messenger.show(result.message ?: if (s.isEdit) "Event berhasil diperbarui." else "Event berhasil ditambahkan.")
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
