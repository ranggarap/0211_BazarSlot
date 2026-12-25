package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.penyimpanan.PdfHelper
import com.example.bazarslot.modeldata.PembayaranDto
import com.example.bazarslot.modeldata.QrisDto
import com.example.bazarslot.modeldata.QrisPembayaranDto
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

class PembayaranListViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val q: String = "",
        val status: String = "",
        val tanggal: String = "",
        val list: ListUiState<PembayaranDto> = ListUiState(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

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
            val result = repo.pembayaran(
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

class PembayaranDetailViewModel(
    private val repo: RepositoryBazarSlot,
    private val pdfHelper: PdfHelper,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val item: PembayaranDto? = null,
        val qris: QrisPembayaranDto? = null,
        val busy: Boolean = false,
        val uploading: Boolean = false,
        val buktiPicked: PickedFile? = null,
        val localBukti: java.io.File? = null,
        val issuing: Boolean = false,
        val issuedDokumenId: Int? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId = -1

    fun load(id: Int, clearLocal: Boolean = true) {
        loadedId = id
        viewModelScope.launch {
            if (clearLocal) {
                _state.update { it.copy(localBukti = null, buktiPicked = null) }
            }
            _state.update { it.copy(loading = it.item == null || it.item?.id_pembayaran != id, error = null) }
            when (val result = repo.pembayaranDetail(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(loading = false, error = null, item = result.data) }
                    when (val qris = repo.pembayaranQris(id)) {
                        is ApiResult.Success -> _state.update { it.copy(qris = qris.data) }
                        is ApiResult.Error -> _state.update { it.copy(qris = QrisPembayaranDto(id_pembayaran = id, jumlah = result.data.jumlah, kode_qris = result.data.kode_qris)) }
                    }
                }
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
        if (loadedId > 0) load(loadedId, clearLocal = false)
    }

    fun onBuktiPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png", "pdf"), 5)
        if (error != null) {
            Messenger.show(error)
        } else {
            _state.update { it.copy(buktiPicked = picked) }
        }
    }

    fun clearPicked() = _state.update { it.copy(buktiPicked = null) }

    fun uploadBukti(context: android.content.Context) {
        val s = _state.value
        val id = s.item?.id_pembayaran ?: return
        val picked = s.buktiPicked
        if (picked == null) {
            Messenger.show("Pilih berkas bukti pembayaran terlebih dahulu.")
            return
        }
        if (s.uploading) return
        viewModelScope.launch {
            _state.update { it.copy(uploading = true) }
            val file = try {
                copyPickedToCache(context, picked)
            } catch (e: Exception) {
                _state.update { it.copy(uploading = false) }
                Messenger.show("Gagal membaca berkas bukti.")
                return@launch
            }
            when (val result = repo.uploadBukti(id, file, picked.mime)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(uploading = false, item = result.data, buktiPicked = null) }
                    Messenger.show(result.message ?: "Bukti pembayaran berhasil diunggah dan menunggu verifikasi.")
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(uploading = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    fun verifikasi(status: String, onDone: () -> Unit = {}) {
        val id = _state.value.item?.id_pembayaran ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.verifikasiPembayaran(id, status)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false, item = result.data) }
                    Messenger.show(result.message ?: "Pembayaran diverifikasi.")
                    onDone()
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /** Membatalkan/menghapus catatan pembayaran yang belum LUNAS (REQ-46). */
    fun batalkan(onDeleted: () -> Unit) {
        val id = _state.value.item?.id_pembayaran ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.deletePembayaran(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show("Pembayaran berhasil dibatalkan.")
                    onDeleted()
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /** Mengunduh bukti bayar melalui endpoint berotorisasi ke cache untuk pratinjau. */
    fun unduhBukti(context: android.content.Context) {
        val item = _state.value.item ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.pembayaranBukti(item.id_pembayaran)) {
                is ApiResult.Success -> {
                    val ext = item.bukti_bayar?.substringAfterLast('.', "jpg")?.ifBlank { "jpg" } ?: "jpg"
                    val dir = java.io.File(context.cacheDir, "uploads").apply { mkdirs() }
                    val file = java.io.File(dir, "bukti_${item.id_pembayaran}.$ext")
                    file.writeBytes(result.data)
                    _state.update { it.copy(busy = false, localBukti = file) }
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /**
     * REQ-57/60: menerbitkan dokumen. Server memberi nomor, aplikasi menyusun PDF
     * dengan PdfDocument di filesDir/dokumen, lalu mengunggah salinannya ke server.
     * Bila unggahan gagal, salinan lokal tetap ada dan ditandai perlu unggah ulang.
     */
    fun terbitkanDokumen(context: android.content.Context, onIssued: (Int) -> Unit) {
        val item = _state.value.item ?: return
        if (_state.value.issuing) return
        viewModelScope.launch {
            _state.update { it.copy(issuing = true) }
            when (val gen = repo.generateDokumen(item.id_pembayaran)) {
                is ApiResult.Success -> {
                    val dto = gen.data
                    var uploadOk = true
                    var uploadMessage: String? = null
                    try {
                        val file = pdfHelper.generate(dto)
                        when (val up = repo.uploadDokumenBerkas(dto.id_dokumen, file)) {
                            is ApiResult.Success -> uploadOk = true
                            is ApiResult.Error -> {
                                uploadOk = false
                                uploadMessage = up.message
                            }
                        }
                    } catch (e: Exception) {
                        uploadOk = false
                        uploadMessage = "Gagal menyusun PDF di perangkat."
                    }
                    if (uploadOk) {
                        pdfHelper.clearPending(dto.nomor_dokumen)
                        Messenger.show("Dokumen berhasil diterbitkan dan salinannya tersimpan di perangkat.")
                    } else {
                        pdfHelper.markPending(dto.nomor_dokumen)
                        Messenger.show("Dokumen diterbitkan, tetapi unggah salinan gagal: ${uploadMessage ?: "gangguan jaringan"}. Anda dapat mengunggah ulang di Detail Dokumen.")
                    }
                    _state.update { it.copy(issuing = false, issuedDokumenId = dto.id_dokumen) }
                    onIssued(dto.id_dokumen)
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(issuing = false) }
                    Messenger.show(gen.message)
                }
            }
        }
    }
}

class QrisViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val qris: QrisDto? = null,
        val saving: Boolean = false,
        val kodeQris: String = "",
        val picked: PickedFile? = null,
        val pickedError: String? = null,
    ) {
        val hasAktif: Boolean get() = !qris?.gambar_url.isNullOrBlank() && (qris?.aktif ?: 0) == 1
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repo.qris()) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, error = null, qris = result.data, kodeQris = result.data.kode_qris.orEmpty())
                }
                is ApiResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun setKode(value: String) = _state.update { it.copy(kodeQris = value) }

    fun onGambarPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png"), 5)
        if (error != null) {
            _state.update { it.copy(pickedError = error) }
        } else {
            _state.update { it.copy(picked = picked, pickedError = null) }
        }
    }

    fun clearPicked() = _state.update { it.copy(picked = null) }

    fun upload(context: android.content.Context) {
        val s = _state.value
        val picked = s.picked
        if (picked == null) {
            Messenger.show("Pilih gambar QRIS terlebih dahulu.")
            return
        }
        if (s.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, pickedError = null) }
            val file = try {
                copyPickedToCache(context, picked)
            } catch (e: Exception) {
                _state.update { it.copy(saving = false) }
                Messenger.show("Gagal membaca berkas gambar QRIS.")
                return@launch
            }
            val kode = s.kodeQris.trim().ifEmpty { "QRIS-BAZARSLOT" }
            when (val result = repo.uploadQris(kode, file, picked.mime)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false, qris = result.data, picked = null, kodeQris = result.data.kode_qris.orEmpty()) }
                    Messenger.show(result.message ?: "Gambar QRIS aktif berhasil diperbarui.")
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(saving = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }
}
