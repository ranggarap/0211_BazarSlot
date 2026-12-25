package com.example.bazarslot.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.penyimpanan.PdfHelper
import com.example.bazarslot.modeldata.DokumenDto
import com.example.bazarslot.repositori.ApiResult
import com.example.bazarslot.repositori.RepositoryBazarSlot
import com.example.bazarslot.bantuan.shareLocalFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class DokumenListViewModel(
    private val repo: RepositoryBazarSlot,
    private val pdfHelper: PdfHelper,
) : ViewModel() {

    data class UiState(
        val q: String = "",
        val jenis: String = "",
        val tanggal: String = "",
        val list: ListUiState<DokumenDto> = ListUiState(),
        val localNomor: Set<String> = emptySet(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setQuery(value: String) = _state.update { it.copy(q = value) }

    fun setJenis(value: String) {
        _state.update { it.copy(jenis = value) }
        load(reset = true)
    }

    fun setTanggal(value: String) {
        _state.update { it.copy(tanggal = value) }
        load(reset = true)
    }

    /** Menyegarkan tanda "tersimpan di perangkat" untuk setiap dokumen pada daftar. */
    fun refreshLocalFlags() {
        val items = _state.value.list.items
        val local = items.filter { pdfHelper.hasLocalCopy(it.nomor_dokumen) }.map { it.nomor_dokumen }.toSet()
        _state.update { it.copy(localNomor = local) }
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
            val result = repo.dokumen(
                q = current.q.trim().ifEmpty { null },
                jenis = current.jenis.ifEmpty { null },
                tanggal = current.tanggal.ifEmpty { null },
                page = targetPage,
            )
            when (result) {
                is ApiResult.Success -> {
                    _state.update { s ->
                        val items = if (reset) result.data else s.list.items + result.data
                        val local = items.filter { pdfHelper.hasLocalCopy(it.nomor_dokumen) }.map { it.nomor_dokumen }.toSet()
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
                            localNomor = local,
                        )
                    }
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

class DokumenDetailViewModel(
    private val repo: RepositoryBazarSlot,
    private val pdfHelper: PdfHelper,
) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val item: DokumenDto? = null,
        val localFile: File? = null,
        val preparing: Boolean = false,
        val busy: Boolean = false,
        val pendingUpload: Boolean = false,
        val localNote: String? = null,
    ) {
        val hasLocal: Boolean get() = localFile != null && localFile.exists()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId = -1

    fun load(id: Int, autoFetch: Boolean = true) {
        loadedId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = it.item?.id_dokumen != id, error = null) }
            when (val result = repo.dokumenDetail(id)) {
                is ApiResult.Success -> {
                    val dto = result.data
                    _state.update {
                        it.copy(
                            loading = false,
                            error = null,
                            item = dto,
                            localFile = pdfHelper.localFileFor(dto).takeIf { f -> f.exists() && f.length() > 0 },
                            pendingUpload = pdfHelper.isPending(dto.nomor_dokumen),
                        )
                    }
                    if (autoFetch && !_state.value.hasLocal) {
                        ambilDariServer(context = null, silent = true)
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
        if (loadedId > 0) load(loadedId, autoFetch = !_state.value.hasLocal)
    }

    /**
     * Mengambil PDF dari server bila salinan lokal tidak ada, lalu menyimpannya ke
     * filesDir/dokumen sebagai salinan lokal baru (REQ-60/61).
     */
    fun ambilDariServer(context: Context?, silent: Boolean = false) {
        val dto = _state.value.item ?: return
        if (_state.value.preparing || _state.value.hasLocal) return
        viewModelScope.launch {
            _state.update { it.copy(preparing = true, localNote = null) }
            when (val result = repo.dokumenPdf(dto.id_dokumen)) {
                is ApiResult.Success -> {
                    try {
                        val file = pdfHelper.saveBytes(dto, result.data)
                        _state.update {
                            it.copy(
                                preparing = false,
                                localFile = file,
                                localNote = "Salinan diambil dari server dan disimpan di perangkat.",
                            )
                        }
                    } catch (e: Exception) {
                        _state.update { it.copy(preparing = false, localNote = "Gagal menyimpan salinan lokal.") }
                        if (!silent) Messenger.show("Gagal menyimpan salinan lokal.")
                    }
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(preparing = false, localNote = null) }
                    if (!silent) Messenger.show(result.message)
                }
            }
        }
    }

    /** Menyusun ulang PDF lokal dari data dokumen (dipakai sebelum unggah ulang). */
    fun susunLokalDariData() {
        val dto = _state.value.item ?: return
        try {
            val file = pdfHelper.generate(dto)
            _state.update { it.copy(localFile = file) }
            Messenger.show("Salinan lokal berhasil disusun di perangkat.")
        } catch (e: Exception) {
            Messenger.show("Gagal menyusun PDF di perangkat.")
        }
    }

    /** Mengunggah salinan PDF lokal ke server (dipakai setelah unggahan gagal). */
    fun unggahUlang() {
        val dto = _state.value.item ?: return
        val file = _state.value.localFile ?: pdfHelper.localFileFor(dto).takeIf { it.exists() }
        if (file == null) {
            Messenger.show("Salinan lokal belum tersedia. Ambil dari server atau susun ulang terlebih dahulu.")
            return
        }
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.uploadDokumenBerkas(dto.id_dokumen, file)) {
                is ApiResult.Success -> {
                    pdfHelper.clearPending(dto.nomor_dokumen)
                    _state.update {
                        it.copy(
                            busy = false,
                            pendingUpload = false,
                            item = result.data,
                            localNote = "Salinan PDF berhasil diunggah ke server.",
                        )
                    }
                    Messenger.show(result.message ?: "Salinan PDF berhasil diunggah ke server.")
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /**
     * REQ-63: Terbitkan Ulang tanpa mengganti nomor. Server memeriksa apakah data
     * berubah (409 bila tetap), lalu aplikasi menyusun ulang PDF lokal dan mengunggahnya.
     */
    fun terbitUlang() {
        val dto = _state.value.item ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.reissueDokumen(dto.id_dokumen)) {
                is ApiResult.Success -> {
                    val baru = result.data
                    var uploadOk = true
                    try {
                        val file = pdfHelper.generate(baru)
                        when (val up = repo.uploadDokumenBerkas(baru.id_dokumen, file)) {
                            is ApiResult.Success -> uploadOk = true
                            is ApiResult.Error -> uploadOk = false
                        }
                    } catch (e: Exception) {
                        uploadOk = false
                    }
                    if (uploadOk) {
                        pdfHelper.clearPending(baru.nomor_dokumen)
                    } else {
                        pdfHelper.markPending(baru.nomor_dokumen)
                    }
                    val local = pdfHelper.localFileFor(baru).takeIf { it.exists() }
                    _state.update {
                        it.copy(
                            busy = false,
                            item = baru,
                            localFile = local,
                            pendingUpload = !uploadOk,
                            localNote = if (uploadOk) "Dokumen diterbitkan ulang. Nomor dokumen tetap." else "Dokumen diterbitkan ulang, tetapi unggah salinan gagal. Gunakan Unggah Ulang.",
                        )
                    }
                    Messenger.show(
                        if (uploadOk) (result.message ?: "Dokumen berhasil diterbitkan ulang.")
                        else "Dokumen diterbitkan ulang, namun unggah salinan ke server gagal.",
                    )
                }
                is ApiResult.Error -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show(result.message)
                }
            }
        }
    }

    /** REQ-64: hanya menghapus salinan lokal; data dan berkas server tidak berubah. */
    fun hapusSalinanLokal() {
        val dto = _state.value.item ?: return
        val deleted = pdfHelper.deleteLocalCopy(dto.nomor_dokumen)
        _state.update { it.copy(localFile = null, pendingUpload = false, localNote = "Salinan lokal dihapus. Data dan berkas di server tetap tersimpan.") }
        Messenger.show(if (deleted) "Salinan lokal berhasil dihapus." else "Salinan lokal tidak ditemukan.")
    }

    /** REQ-62: bagikan salinan lokal melalui FileProvider dan menu berbagi Android. */
    fun bagikan(context: Context) {
        val dto = _state.value.item ?: return
        val file = _state.value.localFile
        if (file == null || !file.exists()) {
            Messenger.show("Salinan lokal belum tersedia. Ambil dari server terlebih dahulu untuk membagikan berkas.")
            return
        }
        try {
            shareLocalFile(context, file, "application/pdf", "Bagikan ${dto.nomor_dokumen}")
        } catch (e: Exception) {
            Messenger.show("Tidak ada aplikasi untuk membagikan berkas PDF.")
        }
    }
}
