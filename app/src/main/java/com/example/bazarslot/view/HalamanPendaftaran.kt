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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bazarslot.modeldata.PendaftaranDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DropdownField
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.FilePickerButton
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.ListStateContent
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.LocalFilePreview
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.view.rememberFilePicker
import com.example.bazarslot.viewmodel.PendaftaranDetailViewModel
import com.example.bazarslot.viewmodel.PendaftaranFormViewModel
import com.example.bazarslot.viewmodel.PendaftaranListViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun PendaftaranListScreen(
    isAdmin: Boolean,
    bottomBar: @Composable () -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val vm = appViewModel { PendaftaranListViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) {
        vm.loadEvents()
        vm.load()
    }

    ScreenScaffold(title = stringResource(R.string.daftar_pendaftaran), bottomBar = bottomBar) { padding ->
        ListStateContent(
            state = state.list,
            onRetry = { vm.load() },
            onLoadMore = { vm.load(reset = false) },
            emptyMessage = if (isAdmin) stringResource(R.string.belum_ada_pendaftaran_tenant) else stringResource(R.string.anda_belum_memiliki_pendaftaran_pilih_event_lalu),
            modifier = Modifier.padding(padding),
            itemKey = { it.id_pendaftaran },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nama_usaha_event_atau_kode_lapak),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                    )
                    DropdownField(
                        label = stringResource(R.string.filter_event),
                        options = listOf("" to stringResource(R.string.semua_event)) + state.events.map { it.id_event.toString() to it.nama_event },
                        selectedValue = state.eventId,
                        onSelect = { vm.setEventId(it) },
                    )
                    StatusFilterChips(
                        options = listOf(
                            "" to stringResource(R.string.semua),
                            "MENUNGGU" to stringResource(R.string.menunggu),
                            "DITERIMA" to stringResource(R.string.diterima),
                            "DITOLAK" to stringResource(R.string.ditolak),
                        ),
                        selected = state.status,
                        onSelect = { vm.setStatus(it.orEmpty()) },
                    )
                }
            },
        ) { item ->
            PendaftaranCard(item = item, showTenant = isAdmin) { onOpenDetail(item.id_pendaftaran) }
        }
    }
}

@Composable
fun PendaftaranCard(item: PendaftaranDto, showTenant: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(item.nama_usaha, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        item.jenis_usaha,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                StatusBadge(status = item.status)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            Text(
                "${item.nama_event ?: "Event"} · Lapak ${item.kode_lapak ?: "-"} (Blok ${item.blok ?: "-"})",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (showTenant && !item.nama_tenant.isNullOrBlank()) {
                Text(
                    stringResource(R.string.tenant_3, item.nama_tenant, item.email ?: "-"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.biaya_sewa?.let { formatRupiah(it) } ?: "-",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.diajukan, formatTanggal(item.created_at)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!item.id_pembayaran.toString().isNullOrBlank() && item.id_pembayaran != null) {
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                Text(
                    stringResource(R.string.pembayaran_2, statusLabel(item.status_pembayaran)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun PendaftaranDetailScreen(
    pendaftaranId: Int,
    isAdmin: Boolean,
    isTenant: Boolean,
    onBack: () -> Unit,
    onEdit: (id: Int, lapakId: Int) -> Unit,
    onOpenPembayaran: (Int) -> Unit,
    onAddProduk: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel(key = "pendaftaran_detail_$pendaftaranId") { PendaftaranDetailViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(pendaftaranId) { vm.load(pendaftaranId, clearLocal = true) }

    var confirmTerima by remember { mutableStateOf(false) }
    var showTolakDialog by remember { mutableStateOf(false) }
    var confirmBatal by remember { mutableStateOf(false) }
    var catatanTolak by remember { mutableStateOf("") }

    if (confirmTerima) {
        ConfirmDialog(
            title = stringResource(R.string.terima_pendaftaran),
            text = stringResource(R.string.penerimaan_akan_mengubah_status_menjadi_diterima),
            confirmLabel = stringResource(R.string.ya_terima),
            onConfirm = { vm.verifikasi("DITERIMA", "") {} },
            onDismiss = { confirmTerima = false },
        )
    }
    if (showTolakDialog) {
        val alasanWajib = stringResource(R.string.alasan_penolakan_wajib_diisi)
        AlertDialog(
            onDismissRequest = { showTolakDialog = false },
            title = { Text(stringResource(R.string.tolak_pendaftaran)) },
            text = {
                Column {
                    Text(stringResource(R.string.tuliskan_alasan_penolakan_lapak_akan_dikembalika), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = catatanTolak,
                        onValueChange = { catatanTolak = it },
                        label = stringResource(R.string.alasan_penolakan),
                        singleLine = false,
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (catatanTolak.isBlank()) {
                            com.example.bazarslot.bantuan.Messenger.show(alasanWajib)
                        } else {
                            vm.verifikasi("DITOLAK", catatanTolak) {
                                showTolakDialog = false
                                catatanTolak = ""
                            }
                        }
                    },
                    enabled = !state.busy,
                ) { Text(stringResource(R.string.tolak), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showTolakDialog = false }) { Text(stringResource(R.string.batal)) } },
        )
    }
    if (confirmBatal) {
        ConfirmDialog(
            title = stringResource(R.string.batalkan_pendaftaran),
            text = stringResource(R.string.pendaftaran_yang_dibatalkan_akan_dihapus_dan_lap),
            confirmLabel = stringResource(R.string.ya_batalkan),
            destructive = true,
            onConfirm = { vm.delete(onDeleted) },
            onDismiss = { confirmBatal = false },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_pendaftaran), onBack = onBack) { padding ->
        val item = state.item
        when {
            state.loading && item == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && item == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(pendaftaranId, clearLocal = true) }) }
            item != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.nama_usaha, style = MaterialTheme.typography.titleLarge)
                        Text(item.jenis_usaha, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusBadge(status = item.status)
                }

                SectionCard(title = stringResource(R.string.data_usaha_tenant)) {
                    InfoRow(stringResource(R.string.nama_tenant), item.nama_tenant)
                    InfoRow(stringResource(R.string.email), item.email)
                    InfoRow(stringResource(R.string.no_hp), item.no_hp)
                    InfoRow(stringResource(R.string.nama_usaha), item.nama_usaha)
                    InfoRow(stringResource(R.string.jenis_usaha), item.jenis_usaha)
                    InfoRow(stringResource(R.string.deskripsi), item.deskripsi)
                    InfoRow(stringResource(R.string.tanggal_daftar), formatTanggal(item.created_at))
                }

                SectionCard(title = stringResource(R.string.event_lapak)) {
                    InfoRow(stringResource(R.string.event), item.nama_event)
                    InfoRow(stringResource(R.string.periode), "${formatTanggal(item.tgl_mulai)} s.d. ${formatTanggal(item.tgl_selesai)}")
                    InfoRow(stringResource(R.string.lokasi), item.lokasi)
                    InfoRow(stringResource(R.string.lapak), "${item.kode_lapak ?: "-"} (Blok ${item.blok ?: "-"})")
                    InfoRow(stringResource(R.string.ukuran), item.ukuran)
                    InfoRow(stringResource(R.string.biaya_sewa), item.biaya_sewa?.let { formatRupiah(it) })
                    InfoRow(stringResource(R.string.jumlah_produk), item.jumlah_produk?.toString())
                }

                SectionCard(title = stringResource(R.string.dokumen_pendukung)) {
                    if (item.dokumen.isNullOrBlank()) {
                        Text(stringResource(R.string.tenant_tidak_mengunggah_dokumen_pendukung), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text(
                            stringResource(R.string.berkas_2, item.dokumen.substringAfterLast('/')),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        OutlinedButton(
                            onClick = { vm.unduhDokumen(context) },
                            enabled = !state.downloading,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                            Text(if (state.downloading) stringResource(R.string.mengunduh) else if (state.localDokumen != null) stringResource(R.string.unduh_ulang_dokumen) else stringResource(R.string.lihat_dokumen))
                        }
                        val local = state.localDokumen
                        if (local != null) {
                            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                            LocalFilePreview(file = local, title = stringResource(R.string.pratinjau_dokumen_pendukung))
                        }
                    }
                }

                SectionCard(title = stringResource(R.string.hasil_verifikasi_pembayaran)) {
                    InfoRow(stringResource(R.string.status_pendaftaran), statusLabel(item.status))
                    InfoRow(stringResource(R.string.catatan_admin), item.catatan_admin)
                    InfoRow(
                        stringResource(R.string.pembayaran),
                        when {
                            item.id_pembayaran == null -> if (item.status == "DITERIMA") stringResource(R.string.belum_ada_tagihan_admin_dapat_membuat_tagihan_ke) else stringResource(R.string.belum_ada_tagihan)
                            else -> "${statusLabel(item.status_pembayaran)} (Tagihan #${item.id_pembayaran})"
                        },
                    )
                    if (item.id_pembayaran != null) {
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        OutlinedButton(
                            onClick = { onOpenPembayaran(item.id_pembayaran) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                            Text(stringResource(R.string.lihat_pembayaran))
                        }
                    }
                }

                if (isAdmin && item.status == "MENUNGGU") {
                    SectionCard(title = stringResource(R.string.verifikasi_pendaftaran)) {
                        Text(
                            stringResource(R.string.periksa_data_usaha_dan_dokumen_pendukung_sebelum),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { confirmTerima = true },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(stringResource(R.string.terima)) }
                            OutlinedButton(
                                onClick = { showTolakDialog = true },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(stringResource(R.string.tolak), color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }

                if (isTenant && item.status == "MENUNGGU") {
                    OutlinedButton(
                        onClick = { onEdit(item.id_pendaftaran, item.id_lapak ?: return@OutlinedButton) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.busy,
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(stringResource(R.string.ubah_data_pendaftaran))
                    }
                }

                if (isTenant && (item.status == "MENUNGGU" || item.status == "DITERIMA")) {
                    OutlinedButton(
                        onClick = { onAddProduk(item.id_pendaftaran) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(stringResource(R.string.tambah_produk_untuk_pendaftaran_ini))
                    }
                }

                if (item.status == "MENUNGGU") {
                    OutlinedButton(
                        onClick = { confirmBatal = true },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.busy,
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(stringResource(R.string.batalkan_pendaftaran_2), color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}

@Composable
fun PendaftaranFormScreen(
    lapakId: Int,
    editId: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val vm = appViewModel(key = "pendaftaran_form_${lapakId}_$editId") { PendaftaranFormViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(lapakId, editId) { vm.init(lapakId, editId) }

    val pickDokumen = rememberFilePicker(arrayOf("application/pdf", "image/jpeg", "image/png")) { picked ->
        vm.onDokumenPicked(picked)
    }

    ScreenScaffold(title = if (editId > 0) stringResource(R.string.ubah_pendaftaran) else stringResource(R.string.form_pendaftaran), onBack = onBack) { padding ->
        when {
            state.loading -> LoadingView(modifier = Modifier.padding(padding))
            state.loadError != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.loadError!!, onRetry = { vm.init(lapakId, editId) }) }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
            ) {
                val lapak = state.lapak
                if (lapak != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
                            Text(
                                stringResource(R.string.lapak_blok, lapak.kode_lapak, lapak.blok ?: "-"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_2dp)))
                            Text(
                                lapak.nama_event ?: stringResource(R.string.event),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                stringResource(R.string.ukuran_biaya, lapak.ukuran ?: "-", formatRupiah(lapak.biaya_sewa)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    if (!state.isEdit && lapak.status != "TERSEDIA") {
                        ErrorBanner(stringResource(R.string.lapak_ini_sudah_tidak_berstatus_tersedia_silakan))
                    }
                } else if (state.isEdit) {
                    Text(stringResource(R.string.data_lapak_tidak_dapat_dimuat_namun_anda_tetap_d), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (state.generalError != null) ErrorBanner(state.generalError)

                SectionCard(title = stringResource(R.string.data_usaha)) {
                    AppTextField(
                        value = state.namaUsaha,
                        onValueChange = { v -> vm.update { it.copy(namaUsaha = v) } },
                        label = stringResource(R.string.nama_usaha),
                        error = state.fieldErrors["nama_usaha"],
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = state.jenisUsaha,
                        onValueChange = { v -> vm.update { it.copy(jenisUsaha = v) } },
                        label = stringResource(R.string.jenis_usaha),
                        hint = stringResource(R.string.misal_kuliner_kerajinan_fashion),
                        error = state.fieldErrors["jenis_usaha"],
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = state.deskripsi,
                        onValueChange = { v -> vm.update { it.copy(deskripsi = v) } },
                        label = stringResource(R.string.deskripsi_usaha_opsional),
                        error = state.fieldErrors["deskripsi"],
                        singleLine = false,
                        minLines = 3,
                    )
                }

                SectionCard(title = stringResource(R.string.dokumen_pendukung)) {
                    if (!state.existingDokumenName.isNullOrBlank() && state.dokumenPicked == null) {
                        Text(
                            stringResource(R.string.dokumen_saat_ini, state.existingDokumenName.orEmpty()),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(
                            stringResource(R.string.pilih_berkas_baru_hanya_bila_ingin_mengganti_dok),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                    }
                    FilePickerButton(
                        label = stringResource(R.string.pilih_dokumen_jpg_png_pdf_maks_5_mb),
                        pickedName = state.dokumenPicked?.name,
                        onClick = pickDokumen,
                        onClear = { vm.update { it.copy(dokumenPicked = null) } },
                        helperText = stringResource(R.string.contoh_ktp_nib_atau_surat_keterangan_usaha_maksi),
                        error = state.fieldErrors["dokumen"],
                    )
                }

                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                PrimaryActionButton(
                    text = if (editId > 0) stringResource(R.string.simpan_perubahan) else stringResource(R.string.kirim_pendaftaran),
                    loading = state.saving,
                    onClick = { vm.save(context) { onSaved() } },
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}
