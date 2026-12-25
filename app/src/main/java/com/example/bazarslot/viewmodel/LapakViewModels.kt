package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.modeldata.LapakDto
import com.example.bazarslot.modeldata.PetaBlok
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.PickedFile
import com.example.bazarslot.bantuan.copyPickedToCache
import com.example.bazarslot.bantuan.validasiBerkas
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LapakGridViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val eventId: Int = -1,
        val loading: Boolean = true,
        val error: String? = null,
        val event: EventDto? = null,
        val peta: List<PetaBlok> = emptyList(),
        val denahUrl: String? = null,
        val statusFilter: String = "",
        val blokFilter: String = "",
        val search: String = "",
        val minBiaya: String = "",
        val maxBiaya: String = "",
    ) {
        val blokList: List<String>
            get() = peta.map { it.blok }.distinct().sorted()

        val filteredPeta: List<PetaBlok>
            get() {
                val min = minBiaya.toIntOrNull()
                val max = maxBiaya.toIntOrNull()
                return peta.mapNotNull { blok ->
                    if (blokFilter.isNotEmpty() && blok.blok != blokFilter) return@mapNotNull null
                    val lapak = (blok.lapak ?: emptyList()).filter { item ->
                        (statusFilter.isEmpty() || item.status == statusFilter) &&
                            (search.isBlank() || item.kode_lapak.contains(search.trim(), ignoreCase = true)) &&
                            (min == null || item.biaya_sewa >= min) &&
                            (max == null || item.biaya_sewa <= max)
                    }
                    if (lapak.isEmpty()) null else blok.copy(lapak = lapak, jumlah = lapak.size)
                }
            }

        val totalLapak: Int get() = peta.sumOf { it.jumlah }

        val ringkasanStatus: Map<String, Int>
            get() = peta.flatMap { it.lapak ?: emptyList() }.groupingBy { it.status }.eachCount()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun init(eventId: Int) {
        // Selalu muat ulang agar status lapak segar setelah kembali dari detail/form.
        _state.update { it.copy(eventId = eventId) }
        load()
    }

    fun setStatusFilter(value: String) = _state.update { it.copy(statusFilter = value) }
    fun setBlokFilter(value: String) = _state.update { it.copy(blokFilter = value) }
    fun setSearch(value: String) = _state.update { it.copy(search = value) }
    fun setMinBiaya(value: String) = _state.update { it.copy(minBiaya = value.filter { c -> c.isDigit() }) }
    fun setMaxBiaya(value: String) = _state.update { it.copy(maxBiaya = value.filter { c -> c.isDigit() }) }

    fun load() {
        val eventId = _state.value.eventId
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val petaDeferred = async { repo.petaLapak(if (eventId > 0) eventId else null) }
            val eventDeferred = async { if (eventId > 0) repo.event(eventId) else null }
            val lapakDeferred = async {
                repo.lapak(eventId = if (eventId > 0) eventId else null, limit = 100)
            }
            val petaResult = petaDeferred.await()
            val eventResult = eventDeferred.await()
            val lapakResult = lapakDeferred.await()
            when (petaResult) {
                is ApiResult.Success -> {
                    val denahDariEvent = (eventResult as? ApiResult.Success)?.data?.banner_url
                    val denahDariLapak = (lapakResult as? ApiResult.Success)?.data
                        ?.firstOrNull { !it.gambar_url.isNullOrBlank() }?.gambar_url
                    _state.update {
                        it.copy(
                            loading = false,
                            error = null,
                            event = (eventResult as? ApiResult.Success)?.data,
                            peta = petaResult.data.peta ?: emptyList(),
                            denahUrl = denahDariEvent ?: denahDariLapak,
                        )
                    }
                }
                is ApiResult.Error -> _state.update {
                    it.copy(loading = false, error = petaResult.message)
                }
            }
        }
    }
}

class LapakDetailViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val lapak: LapakDto? = null,
        val busy: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId = -1

    fun load(id: Int) {
        loadedId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repo.lapakDetail(id)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, error = null, lapak = result.data) }
                is ApiResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun refresh() {
        if (loadedId > 0) load(loadedId)
    }

    /** Menandai lapak TERSEDIA atau DIPESAN secara manual (REQ-24). */
    fun setStatus(status: String) {
        val id = _state.value.lapak?.id_lapak ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.updateLapakStatus(id, status)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, lapak = result.data) }
                    Messenger.show(result.message ?: "Status lapak diperbarui.")
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _state.value.lapak?.id_lapak ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.deleteLapak(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show("Lapak berhasil dihapus.")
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

class LapakFormViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class FormState(
        val editId: Int = -1,
        val initialEventId: Int = -1,
        val loading: Boolean = true,
        val saving: Boolean = false,
        val loadError: String? = null,
        val events: List<EventDto> = emptyList(),
        val idEvent: String = "",
        val blok: String = "",
        val kodeLapak: String = "",
        val ukuran: String = "",
        val biayaSewa: String = "",
        val fasilitas: String = "",
        val status: String = "TERSEDIA",
        val gambarUrl: String? = null,
        val gambarPicked: PickedFile? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val generalError: String? = null,
    ) {
        val isEdit: Boolean get() = editId > 0
    }

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun init(eventId: Int, editId: Int) {
        if (_state.value.editId == editId && _state.value.initialEventId == eventId && !_state.value.loading) return
        _state.value = FormState(
            editId = editId,
            initialEventId = eventId,
            loading = true,
            idEvent = if (eventId > 0) eventId.toString() else "",
        )
        viewModelScope.launch {
            val eventsDeferred = async { repo.events(limit = 100) }
            val lapakDeferred = async { if (editId > 0) repo.lapakDetail(editId) else null }
            val eventsResult = eventsDeferred.await()
            val lapakResult = lapakDeferred.await()

            val events = (eventsResult as? ApiResult.Success)?.data ?: emptyList()
            if (editId > 0 && lapakResult is ApiResult.Error) {
                _state.update { it.copy(loading = false, loadError = lapakResult.message, events = events) }
                return@launch
            }
            val lapak = (lapakResult as? ApiResult.Success)?.data
            _state.update {
                it.copy(
                    loading = false,
                    loadError = null,
                    events = events,
                    idEvent = lapak?.id_event?.toString() ?: it.idEvent,
                    blok = lapak?.blok.orEmpty(),
                    kodeLapak = lapak?.kode_lapak.orEmpty(),
                    ukuran = lapak?.ukuran.orEmpty(),
                    biayaSewa = lapak?.biaya_sewa?.toString() ?: "",
                    fasilitas = lapak?.fasilitas.orEmpty(),
                    status = lapak?.status ?: "TERSEDIA",
                    gambarUrl = lapak?.gambar_url,
                )
            }
        }
    }

    fun update(transform: (FormState) -> FormState) {
        _state.update { transform(it).copy(generalError = null) }
    }

    fun onGambarPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png"), 5)
        if (error != null) {
            _state.update { it.copy(fieldErrors = it.fieldErrors + ("gambar" to error)) }
        } else {
            _state.update { it.copy(gambarPicked = picked, fieldErrors = it.fieldErrors - "gambar") }
        }
    }

    fun save(context: android.content.Context, onSaved: () -> Unit) {
        val s = _state.value
        if (s.saving) return
        val errors = mutableMapOf<String, String>()
        val idEvent = s.idEvent.toIntOrNull()
        if (idEvent == null || idEvent <= 0) errors["id_event"] = "Event wajib dipilih."
        if (s.blok.isBlank()) errors["blok"] = "Blok wajib diisi (misal A)."
        if (s.kodeLapak.isBlank()) errors["kode_lapak"] = "Kode lapak wajib diisi (misal A01)."
        if (s.ukuran.isBlank()) errors["ukuran"] = "Ukuran lapak wajib diisi (misal 3x3 m)."
        val biaya = s.biayaSewa.toIntOrNull()
        if (biaya == null || biaya < 0) errors["biaya_sewa"] = "Biaya sewa harus bilangan bulat tidak negatif."
        if (errors.isNotEmpty()) {
            _state.update { it.copy(fieldErrors = errors, generalError = null) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, generalError = null, fieldErrors = emptyMap()) }
            val file = s.gambarPicked?.let {
                try {
                    copyPickedToCache(context, it)
                } catch (e: Exception) {
                    Messenger.show("Gagal membaca berkas gambar.")
                    null
                }
            }
            val fields = mutableMapOf(
                "id_event" to idEvent.toString(),
                "blok" to s.blok.trim().uppercase(),
                "kode_lapak" to s.kodeLapak.trim().uppercase(),
                "ukuran" to s.ukuran.trim(),
                "biaya_sewa" to biaya.toString(),
                "fasilitas" to s.fasilitas.trim(),
            )
            if (!s.isEdit) fields["status"] = "TERSEDIA"
            val result = if (s.isEdit) {
                repo.updateLapak(s.editId, fields, file, s.gambarPicked?.mime)
            } else {
                repo.createLapak(fields, file, s.gambarPicked?.mime)
            }
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    Messenger.show(result.message ?: if (s.isEdit) "Lapak berhasil diperbarui." else "Lapak berhasil ditambahkan.")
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
