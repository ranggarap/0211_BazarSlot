package com.example.bazarslot.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.modeldata.PendaftaranDto
import com.example.bazarslot.modeldata.ProdukDto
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

class ProdukListViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val q: String = "",
        val kategori: String = "",
        val minHarga: String = "",
        val maxHarga: String = "",
        val showFilter: Boolean = false,
        val list: ListUiState<ProdukDto> = ListUiState(),
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun setQuery(value: String) = _state.update { it.copy(q = value) }
    fun setKategori(value: String) = _state.update { it.copy(kategori = value) }
    fun setMinHarga(value: String) = _state.update { it.copy(minHarga = value.filter { c -> c.isDigit() }) }
    fun setMaxHarga(value: String) = _state.update { it.copy(maxHarga = value.filter { c -> c.isDigit() }) }
    fun toggleFilter() = _state.update { it.copy(showFilter = !it.showFilter) }

    fun resetFilter() {
        _state.update { it.copy(kategori = "", minHarga = "", maxHarga = "") }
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
            val result = repo.produk(
                q = current.q.trim().ifEmpty { null },
                kategori = current.kategori.trim().ifEmpty { null },
                minHarga = current.minHarga.toIntOrNull(),
                maxHarga = current.maxHarga.toIntOrNull(),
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

class ProdukDetailViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class UiState(
        val loading: Boolean = true,
        val error: String? = null,
        val item: ProdukDto? = null,
        val busy: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()
    private var loadedId = -1

    fun load(id: Int) {
        loadedId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repo.produkDetail(id)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, error = null, item = result.data) }
                is ApiResult.Error -> _state.update { it.copy(loading = false, error = result.message) }
            }
        }
    }

    fun refresh() {
        if (loadedId > 0) load(loadedId)
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _state.value.item?.id_produk ?: return
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            when (val result = repo.deleteProduk(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(busy = false) }
                    Messenger.show("Produk berhasil dihapus.")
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

class ProdukFormViewModel(private val repo: RepositoryBazarSlot) : ViewModel() {

    data class FormState(
        val editId: Int = -1,
        val initialPendaftaranId: Int = -1,
        val loading: Boolean = true,
        val saving: Boolean = false,
        val loadError: String? = null,
        val pendaftaranOptions: List<PendaftaranDto> = emptyList(),
        val idPendaftaran: String = "",
        val namaProduk: String = "",
        val kategori: String = "",
        val deskripsi: String = "",
        val harga: String = "",
        val stok: String = "",
        val gambarUrl: String? = null,
        val gambarPicked: PickedFile? = null,
        val fieldErrors: Map<String, String> = emptyMap(),
        val generalError: String? = null,
    ) {
        val isEdit: Boolean get() = editId > 0
    }

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    fun init(pendaftaranId: Int, editId: Int) {
        if (_state.value.editId == editId && _state.value.initialPendaftaranId == pendaftaranId && !_state.value.loading) return
        _state.value = FormState(
            editId = editId,
            initialPendaftaranId = pendaftaranId,
            loading = true,
            idPendaftaran = if (pendaftaranId > 0) pendaftaranId.toString() else "",
        )
        viewModelScope.launch {
            val pendaftaranDeferred = async { repo.pendaftaran(limit = 100) }
            val produkDeferred = async { if (editId > 0) repo.produkDetail(editId) else null }
            val pendaftaranResult = pendaftaranDeferred.await()
            val produkResult = produkDeferred.await()

            val options = (pendaftaranResult as? ApiResult.Success)?.data
                ?.filter { it.status == "MENUNGGU" || it.status == "DITERIMA" }
                ?: emptyList()
            if (editId > 0 && produkResult is ApiResult.Error) {
                _state.update { it.copy(loading = false, loadError = produkResult.message, pendaftaranOptions = options) }
                return@launch
            }
            val produk = (produkResult as? ApiResult.Success)?.data
            _state.update {
                it.copy(
                    loading = false,
                    loadError = null,
                    pendaftaranOptions = options,
                    idPendaftaran = produk?.id_pendaftaran?.toString() ?: it.idPendaftaran,
                    namaProduk = produk?.nama_produk ?: it.namaProduk,
                    kategori = produk?.kategori ?: it.kategori,
                    deskripsi = produk?.deskripsi ?: it.deskripsi,
                    harga = produk?.harga?.toString() ?: it.harga,
                    stok = produk?.stok?.toString() ?: it.stok,
                    gambarUrl = produk?.gambar_url,
                )
            }
        }
    }

    fun update(transform: (FormState) -> FormState) {
        _state.update { transform(it).copy(generalError = null) }
    }

    fun onGambarPicked(picked: PickedFile) {
        val error = validasiBerkas(picked, listOf("jpg", "jpeg", "png"), 3)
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
        val idPendaftaran = s.idPendaftaran.toIntOrNull()
        if (idPendaftaran == null || idPendaftaran <= 0) errors["id_pendaftaran"] = "Pendaftaran wajib dipilih."
        if (s.namaProduk.isBlank()) errors["nama_produk"] = "Nama produk wajib diisi."
        if (s.kategori.isBlank()) errors["kategori"] = "Kategori produk wajib diisi."
        val harga = s.harga.toIntOrNull()
        if (harga == null || harga < 0) errors["harga"] = "Harga harus bilangan bulat tidak negatif."
        val stok = s.stok.toIntOrNull()
        if (stok == null || stok < 0) errors["stok"] = "Stok harus bilangan bulat tidak negatif."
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
                    Messenger.show("Gagal membaca berkas gambar produk.")
                    null
                }
            }
            val fields = mutableMapOf(
                "nama_produk" to s.namaProduk.trim(),
                "kategori" to s.kategori.trim(),
                "deskripsi" to s.deskripsi.trim(),
                "harga" to harga.toString(),
                "stok" to stok.toString(),
            )
            val result = if (s.isEdit) {
                repo.updateProduk(s.editId, fields, file, s.gambarPicked?.mime)
            } else {
                fields["id_pendaftaran"] = idPendaftaran.toString()
                repo.createProduk(fields, file, s.gambarPicked?.mime)
            }
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    Messenger.show(result.message ?: if (s.isEdit) "Produk berhasil diperbarui." else "Produk berhasil ditambahkan.")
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
