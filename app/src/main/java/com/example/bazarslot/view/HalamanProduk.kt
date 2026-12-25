package com.example.bazarslot.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.modeldata.ProdukDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DropdownField
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.FilePickerButton
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.ListStateContent
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.RemoteImage
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.view.rememberFilePicker
import com.example.bazarslot.viewmodel.ProdukDetailViewModel
import com.example.bazarslot.viewmodel.ProdukFormViewModel
import com.example.bazarslot.viewmodel.ProdukListViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun ProdukListScreen(
    isTenant: Boolean,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onAddProduk: () -> Unit,
) {
    val vm = appViewModel { ProdukListViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val currentUserId = SessionManager.user.collectAsState().value?.id
    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(
        title = stringResource(R.string.daftar_produk),
        onBack = onBack,
        floatingActionButton = {
            if (isTenant) {
                ExtendedFloatingActionButton(onClick = onAddProduk) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                    Text(stringResource(R.string.tambah))
                }
            }
        },
    ) { padding ->
        ListStateContent(
            state = state.list,
            onRetry = { vm.load() },
            onLoadMore = { vm.load(reset = false) },
            emptyMessage = if (isTenant) stringResource(R.string.anda_belum_menambahkan_produk_tekan_tambah_untuk)
            else stringResource(R.string.belum_ada_produk_yang_ditambahkan_tenant),
            modifier = Modifier.padding(padding),
            itemKey = { it.id_produk },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nama_atau_kategori_produk),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                    )
                    OutlinedButton(onClick = { vm.toggleFilter() }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(if (state.showFilter) stringResource(R.string.sembunyikan_filter) else stringResource(R.string.filter_kategori_harga))
                    }
                    if (state.showFilter) {
                        AppTextField(
                            value = state.kategori,
                            onValueChange = { vm.setKategori(it) },
                            label = stringResource(R.string.kategori),
                            hint = stringResource(R.string.misal_makanan_minuman_kerajinan),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
                            AppTextField(
                                value = state.minHarga,
                                onValueChange = { vm.setMinHarga(it) },
                                label = stringResource(R.string.harga_min_rp),
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                            )
                            AppTextField(
                                value = state.maxHarga,
                                onValueChange = { vm.setMaxHarga(it) },
                                label = stringResource(R.string.harga_maks_rp),
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { vm.resetFilter() }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.reset)) }
                            OutlinedButton(onClick = { vm.load() }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.terapkan)) }
                        }
                    }
                }
            },
        ) { item ->
            ProdukCard(
                item = item,
                showOwner = !isTenant,
                isMine = isTenant && item.id_user == currentUserId,
            ) { onOpenDetail(item.id_produk) }
        }
    }
}

@Composable
private fun ProdukCard(item: ProdukDto, showOwner: Boolean, isMine: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Row(Modifier.padding(dimensionResource(R.dimen.ukuran_10dp)), verticalAlignment = Alignment.CenterVertically) {
            RemoteImage(
                url = item.gambar_url,
                contentDescription = stringResource(R.string.gambar, item.nama_produk),
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_76dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_12dp)))
            Column(Modifier.weight(1f)) {
                Text(item.nama_produk, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    item.kategori ?: "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                Text(
                    formatRupiah(item.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(R.string.stok, item.stok) + (if (showOwner && !item.nama_usaha.isNullOrBlank()) stringResource(R.string.teks, item.nama_usaha) else ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (isMine) {
                StatusBadge(status = "ASLI", label = stringResource(R.string.milik_anda))
            }
        }
    }
}

@Composable
fun ProdukDetailScreen(
    produkId: Int,
    isAdmin: Boolean,
    isTenant: Boolean,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel(key = "produk_detail_$produkId") { ProdukDetailViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val currentUserId = SessionManager.user.collectAsState().value?.id
    val isTenantOwner = isTenant && state.item?.id_user != null && state.item?.id_user == currentUserId
    LaunchedEffect(produkId) { vm.load(produkId) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.hapus_produk),
            text = stringResource(R.string.produk_akan_dihapus_beserta_gambarnya_tindakan_i),
            confirmLabel = stringResource(R.string.ya_hapus),
            destructive = true,
            onConfirm = { vm.delete(onDeleted) },
            onDismiss = { confirmDelete = false },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_produk), onBack = onBack) { padding ->
        val item = state.item
        when {
            state.loading && item == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && item == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(produkId) }) }
            item != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                RemoteImage(
                    url = item.gambar_url,
                    contentDescription = stringResource(R.string.gambar, item.nama_produk),
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_220dp)),
                    contentScale = ContentScale.Crop,
                )
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(item.nama_produk, style = MaterialTheme.typography.titleLarge)
                        Text(
                            item.kategori ?: "-",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusBadge(status = item.status_pendaftaran, label = item.status_pendaftaran?.let { stringResource(R.string.pendaftaran_2, statusLabel(it)) } ?: stringResource(R.string.produk))
                }
                Text(
                    formatRupiah(item.harga),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                SectionCard(title = stringResource(R.string.data_produk)) {
                    InfoRow(stringResource(R.string.nama_produk), item.nama_produk)
                    InfoRow(stringResource(R.string.kategori), item.kategori)
                    InfoRow(stringResource(R.string.harga), formatRupiah(item.harga))
                    InfoRow(stringResource(R.string.stok_2), item.stok.toString())
                    InfoRow(stringResource(R.string.deskripsi), item.deskripsi)
                    InfoRow(stringResource(R.string.nama_usaha), item.nama_usaha)
                    InfoRow(stringResource(R.string.status_pendaftaran), item.status_pendaftaran?.let { statusLabel(it) })
                }
                if (isTenantOwner) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onEdit(item.id_produk) },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.ubah))
                        }
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            enabled = !state.busy,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                        }
                    }
                } else if (isAdmin) {
                    Text(
                        stringResource(R.string.admin_hanya_dapat_melihat_dan_mencari_produk_per),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}

@Composable
fun ProdukFormScreen(
    pendaftaranId: Int,
    editId: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val vm = appViewModel(key = "produk_form_${pendaftaranId}_$editId") { ProdukFormViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(pendaftaranId, editId) { vm.init(pendaftaranId, editId) }

    val pickGambar = rememberFilePicker(arrayOf("image/jpeg", "image/png")) { picked ->
        vm.onGambarPicked(picked)
    }

    ScreenScaffold(title = if (editId > 0) stringResource(R.string.ubah_produk) else stringResource(R.string.tambah_produk), onBack = onBack) { padding ->
        when {
            state.loading -> LoadingView(modifier = Modifier.padding(padding))
            state.loadError != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.loadError!!, onRetry = { vm.init(pendaftaranId, editId) }) }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
            ) {
                if (state.generalError != null) ErrorBanner(state.generalError)
                if (state.pendaftaranOptions.isEmpty() && !state.isEdit) {
                    ErrorBanner(stringResource(R.string.belum_ada_pendaftaran_aktif_menunggu_diterima_da))
                }
                DropdownField(
                    label = stringResource(R.string.pendaftaran),
                    options = state.pendaftaranOptions.map {
                        it.id_pendaftaran.toString() to "${it.nama_event ?: "Event"} — Lapak ${it.kode_lapak ?: "-"} (${statusLabel(it.status)})"
                    },
                    selectedValue = state.idPendaftaran.ifEmpty { null },
                    onSelect = { v -> vm.update { it.copy(idPendaftaran = v) } },
                    error = state.fieldErrors["id_pendaftaran"],
                    enabled = !state.isEdit,
                )
                AppTextField(
                    value = state.namaProduk,
                    onValueChange = { v -> vm.update { it.copy(namaProduk = v) } },
                    label = stringResource(R.string.nama_produk),
                    error = state.fieldErrors["nama_produk"],
                )
                AppTextField(
                    value = state.kategori,
                    onValueChange = { v -> vm.update { it.copy(kategori = v) } },
                    label = stringResource(R.string.kategori),
                    hint = stringResource(R.string.misal_makanan_minuman_kerajinan),
                    error = state.fieldErrors["kategori"],
                )
                AppTextField(
                    value = state.deskripsi,
                    onValueChange = { v -> vm.update { it.copy(deskripsi = v) } },
                    label = stringResource(R.string.deskripsi_opsional),
                    error = state.fieldErrors["deskripsi"],
                    singleLine = false,
                    minLines = 3,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
                    AppTextField(
                        value = state.harga,
                        onValueChange = { v -> vm.update { it.copy(harga = v.filter { c -> c.isDigit() }) } },
                        label = stringResource(R.string.harga_rp),
                        error = state.fieldErrors["harga"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    AppTextField(
                        value = state.stok,
                        onValueChange = { v -> vm.update { it.copy(stok = v.filter { c -> c.isDigit() }) } },
                        label = stringResource(R.string.stok_2),
                        error = state.fieldErrors["stok"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (state.harga.toIntOrNull() != null) {
                    Text(
                        stringResource(R.string.harga_2, formatRupiah(state.harga.toIntOrNull())),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (!state.gambarUrl.isNullOrBlank() && state.gambarPicked == null) {
                    Text(stringResource(R.string.gambar_produk_saat_ini), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    RemoteImage(
                        url = state.gambarUrl,
                        contentDescription = stringResource(R.string.gambar_produk_saat_ini),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_170dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
                FilePickerButton(
                    label = stringResource(R.string.pilih_gambar_produk_jpg_png_maks_3_mb),
                    pickedName = state.gambarPicked?.name,
                    onClick = pickGambar,
                    onClear = { vm.update { it.copy(gambarPicked = null) } },
                    helperText = stringResource(R.string.opsional_format_jpg_atau_png_maksimal_3_mb),
                    error = state.fieldErrors["gambar"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                PrimaryActionButton(
                    text = if (editId > 0) stringResource(R.string.simpan_perubahan) else stringResource(R.string.simpan_produk),
                    loading = state.saving,
                    onClick = { vm.save(context) { onSaved() } },
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}
