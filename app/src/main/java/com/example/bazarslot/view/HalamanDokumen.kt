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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.bazarslot.modeldata.DokumenDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DateField
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.ListStateContent
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.PdfPreview
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SecondaryActionButton
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.viewmodel.DokumenDetailViewModel
import com.example.bazarslot.viewmodel.DokumenListViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun DokumenListScreen(
    isTenant: Boolean,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val vm = appViewModel { DokumenListViewModel(it.repository, it.pdfHelper) }
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(title = stringResource(R.string.daftar_dokumen), onBack = onBack) { padding ->
        ListStateContent(
            state = state.list,
            onRetry = { vm.load() },
            onLoadMore = { vm.load(reset = false) },
            emptyMessage = if (isTenant) stringResource(R.string.belum_ada_dokumen_dokumen_terbit_setelah_pendaft)
            else stringResource(R.string.belum_ada_dokumen_yang_diterbitkan_tenant),
            modifier = Modifier.padding(padding),
            itemKey = { it.id_dokumen },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nomor_dokumen_nama_tenant_atau_usaha),
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                    )
                    StatusFilterChips(
                        options = listOf("" to stringResource(R.string.semua), "ASLI" to stringResource(R.string.asli), "TERBIT_ULANG" to stringResource(R.string.terbit_ulang)),
                        selected = state.jenis,
                        onSelect = { vm.setJenis(it.orEmpty()) },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DateField(
                            label = stringResource(R.string.tanggal_terbit_opsional),
                            value = state.tanggal,
                            onValueChange = { vm.setTanggal(it) },
                            modifier = Modifier.weight(1f),
                        )
                        if (state.tanggal.isNotEmpty()) {
                            IconButton(onClick = { vm.setTanggal("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.hapus_filter_tanggal))
                            }
                        }
                    }
                }
            },
        ) { item ->
            DokumenCard(
                item = item,
                tersimpan = state.localNomor.contains(item.nomor_dokumen),
            ) { onOpenDetail(item.id_dokumen) }
        }
    }
}

@Composable
private fun DokumenCard(item: DokumenDto, tersimpan: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(item.nomor_dokumen, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.bukti_pembayaran_surat_izin_berjualan),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                StatusBadge(status = item.jenis)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            Text(
                "${item.nama_usaha ?: "-"} · ${item.nama_event ?: "Event"}",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (!item.nama_tenant.isNullOrBlank()) {
                Text(stringResource(R.string.tenant_2, item.nama_tenant), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.terbit, formatTanggal(item.tgl_terbit)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    if (tersimpan) Icons.Default.CloudDone else Icons.Default.CloudOff,
                    contentDescription = null,
                    tint = if (tersimpan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_15dp)),
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                Text(
                    if (tersimpan) stringResource(R.string.tersimpan_di_perangkat) else stringResource(R.string.belum_tersimpan_di_perangkat),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tersimpan) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun DokumenDetailScreen(
    dokumenId: Int,
    isTenant: Boolean,
    onBack: () -> Unit,
) {
    val vm = appViewModel(key = "dokumen_detail_$dokumenId") { DokumenDetailViewModel(it.repository, it.pdfHelper) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(dokumenId) { vm.load(dokumenId) }

    var confirmDeleteLocal by remember { mutableStateOf(false) }
    var confirmTerbitUlang by remember { mutableStateOf(false) }

    if (confirmDeleteLocal) {
        ConfirmDialog(
            title = stringResource(R.string.hapus_salinan_lokal),
            text = stringResource(R.string.salinan_pdf_di_perangkat_akan_dihapus_data_dan_b),
            confirmLabel = stringResource(R.string.ya_hapus_salinan),
            destructive = true,
            onConfirm = { vm.hapusSalinanLokal() },
            onDismiss = { confirmDeleteLocal = false },
        )
    }
    if (confirmTerbitUlang) {
        ConfirmDialog(
            title = stringResource(R.string.terbitkan_ulang_dokumen),
            text = stringResource(R.string.nomor_dokumen_tetap_dan_jenis_berubah_menjadi_te),
            confirmLabel = stringResource(R.string.ya_terbitkan_ulang),
            onConfirm = { vm.terbitUlang() },
            onDismiss = { confirmTerbitUlang = false },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_dokumen), onBack = onBack) { padding ->
        val item = state.item
        when {
            state.loading && item == null -> LoadingView(modifier = Modifier.padding(padding), text = stringResource(R.string.memuat_dokumen))
            state.error != null && item == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(dokumenId) }) }
            item != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(item.nomor_dokumen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            stringResource(R.string.bukti_pembayaran_surat_izin_berjualan),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                    StatusBadge(status = item.jenis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (state.hasLocal) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (state.hasLocal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)),
                    )
                    Text(
                        if (state.hasLocal) stringResource(R.string.tersimpan_di_perangkat_filesdir_dokumen) else stringResource(R.string.belum_tersimpan_di_perangkat),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.hasLocal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (state.pendingUpload) {
                    ErrorBanner(stringResource(R.string.salinan_lokal_pdf_sudah_tersusun_di_perangkat_te))
                }

                SectionCard(title = stringResource(R.string.pratinjau_pdf)) {
                    if (state.hasLocal) {
                        PdfPreview(file = state.localFile)
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_120dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (state.preparing) stringResource(R.string.mengambil_salinan_pdf_dari_server) else stringResource(R.string.salinan_lokal_tidak_tersedia),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (!state.localNote.isNullOrBlank()) {
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(state.localNote!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    if (!state.hasLocal) {
                        PrimaryActionButton(
                            text = stringResource(R.string.ambil_salinan_dari_server),
                            loading = state.preparing,
                            onClick = { vm.ambilDariServer(context) },
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                    }
                    if (state.pendingUpload) {
                        PrimaryActionButton(
                            text = stringResource(R.string.unggah_ulang_salinan_ke_server),
                            loading = state.busy,
                            onClick = { vm.unggahUlang() },
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                    }
                    if (state.hasLocal) {
                        PrimaryActionButton(
                            text = stringResource(R.string.bagikan_pdf),
                            onClick = { vm.bagikan(context) },
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                        SecondaryActionButton(
                            text = stringResource(R.string.hapus_salinan_lokal_2),
                            enabled = !state.busy,
                            onClick = { confirmDeleteLocal = true },
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(
                            stringResource(R.string.menghapus_salinan_lokal_tidak_menghapus_data_dan),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (!state.preparing) {
                        Text(
                            stringResource(R.string.anda_juga_dapat_menyusun_ulang_pdf_lokal_dari_da),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                        OutlinedButton(
                            onClick = { vm.susunLokalDariData() },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(stringResource(R.string.susun_ulang_pdf_lokal)) }
                    }
                }

                if (isTenant) {
                    SectionCard(title = stringResource(R.string.terbitkan_ulang)) {
                        Text(
                            stringResource(R.string.terbitkan_ulang_setelah_data_tenant_lapak_atau_p),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                        PrimaryActionButton(
                            text = stringResource(R.string.terbitkan_ulang_dokumen_2),
                            loading = state.busy,
                            onClick = { confirmTerbitUlang = true },
                        )
                    }
                }

                SectionCard(title = stringResource(R.string.data_dokumen)) {
                    InfoRow(stringResource(R.string.nomor_dokumen), item.nomor_dokumen)
                    InfoRow(stringResource(R.string.jenis), statusLabel(item.jenis))
                    InfoRow(stringResource(R.string.tanggal_terbit), formatTanggal(item.tgl_terbit))
                    InfoRow(stringResource(R.string.status_pembayaran), item.status_pembayaran?.let { statusLabel(it) })
                    InfoRow(stringResource(R.string.nama_tenant), item.nama_tenant)
                    InfoRow(stringResource(R.string.nama_usaha), item.nama_usaha)
                    InfoRow(stringResource(R.string.jenis_usaha), item.jenis_usaha)
                    InfoRow(stringResource(R.string.event), item.nama_event)
                    InfoRow(stringResource(R.string.periode), "${formatTanggal(item.tgl_mulai)} s.d. ${formatTanggal(item.tgl_selesai)}")
                    InfoRow(stringResource(R.string.lokasi), item.lokasi)
                    InfoRow(stringResource(R.string.lapak), "${item.kode_lapak ?: "-"} (Blok ${item.blok ?: "-"})")
                    InfoRow(stringResource(R.string.jumlah_pembayaran), item.jumlah?.let { formatRupiah(it) })
                    InfoRow(stringResource(R.string.kode_qris), item.kode_qris)
                    InfoRow(stringResource(R.string.waktu_bayar), formatTanggal(item.tgl_bayar))
                    InfoRow(stringResource(R.string.waktu_verifikasi), formatTanggal(item.verified_at))
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}
