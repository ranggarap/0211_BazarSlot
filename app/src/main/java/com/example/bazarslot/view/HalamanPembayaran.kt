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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bazarslot.modeldata.PembayaranDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DateField
import com.example.bazarslot.view.EmptyView
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.FilePickerButton
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.ListStateContent
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.LocalFilePreview
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.RemoteImage
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.view.rememberFilePicker
import com.example.bazarslot.viewmodel.PembayaranDetailViewModel
import com.example.bazarslot.viewmodel.PembayaranListViewModel
import com.example.bazarslot.viewmodel.QrisViewModel
import com.example.bazarslot.ui.theme.AmberContainer
import com.example.bazarslot.ui.theme.AmberOnContainer
import com.example.bazarslot.ui.theme.BlueContainer
import com.example.bazarslot.ui.theme.BlueOnContainer
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun BayarListScreen(
    isAdmin: Boolean,
    bottomBar: @Composable () -> Unit,
    onOpenDetail: (Int) -> Unit,
) {
    val vm = appViewModel { PembayaranListViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(title = stringResource(R.string.daftar_pembayaran), bottomBar = bottomBar) { padding ->
        ListStateContent(
            state = state.list,
            onRetry = { vm.load() },
            onLoadMore = { vm.load(reset = false) },
            emptyMessage = if (isAdmin) stringResource(R.string.belum_ada_tagihan_pembayaran) else stringResource(R.string.belum_ada_tagihan_tagihan_muncul_otomatis_setela),
            modifier = Modifier.padding(padding),
            itemKey = { it.id_pembayaran },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nama_tenant_usaha_atau_kode_qris),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                    )
                    StatusFilterChips(
                        options = listOf(
                            "" to stringResource(R.string.semua),
                            "BELUM_BAYAR" to stringResource(R.string.belum_bayar),
                            "MENUNGGU_VERIFIKASI" to stringResource(R.string.menunggu_verifikasi),
                            "LUNAS" to stringResource(R.string.lunas),
                            "DITOLAK" to stringResource(R.string.ditolak),
                        ),
                        selected = state.status,
                        onSelect = { vm.setStatus(it.orEmpty()) },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DateField(
                            label = stringResource(R.string.filter_tanggal_opsional),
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
            PembayaranCard(item = item, showTenant = isAdmin) { onOpenDetail(item.id_pembayaran) }
        }
    }
}

@Composable
fun PembayaranCard(item: PembayaranDto, showTenant: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(item.nama_usaha ?: stringResource(R.string.tagihan, item.id_pembayaran), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${item.nama_event ?: "Event"} · Lapak ${item.kode_lapak ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                StatusBadge(status = item.status)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            if (showTenant && !item.nama_tenant.isNullOrBlank()) {
                Text(stringResource(R.string.tenant_2, item.nama_tenant), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_2dp)))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatRupiah(item.jumlah),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(R.string.tagihan, item.id_pembayaran),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_2dp)))
            Text(
                stringResource(R.string.dibuat, formatTanggal(item.created_at)) + (item.tgl_bayar?.let { stringResource(R.string.dibayar_2, formatTanggal(it)) } ?: "") +
                    (item.kode_qris?.let { stringResource(R.string.qris, it) } ?: ""),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun BayarDetailScreen(
    pembayaranId: Int,
    isAdmin: Boolean,
    isTenant: Boolean,
    onBack: () -> Unit,
    onOpenDokumen: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel(key = "bayar_detail_$pembayaranId") { PembayaranDetailViewModel(it.repository, it.pdfHelper) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(pembayaranId) { vm.load(pembayaranId) }

    var confirmLunas by remember { mutableStateOf(false) }
    var confirmTolak by remember { mutableStateOf(false) }
    var confirmBatal by remember { mutableStateOf(false) }

    val pickBukti = rememberFilePicker(arrayOf("application/pdf", "image/jpeg", "image/png")) { picked ->
        vm.onBuktiPicked(picked)
    }

    if (confirmLunas) {
        ConfirmDialog(
            title = stringResource(R.string.setujui_pembayaran),
            text = stringResource(R.string.pembayaran_akan_berstatus_lunas_dan_lapak_menjad),
            confirmLabel = stringResource(R.string.ya_setujui),
            onConfirm = { vm.verifikasi("LUNAS") },
            onDismiss = { confirmLunas = false },
        )
    }
    if (confirmTolak) {
        ConfirmDialog(
            title = stringResource(R.string.tolak_bukti_pembayaran),
            text = stringResource(R.string.pembayaran_akan_berstatus_ditolak_dan_lapak_teta),
            confirmLabel = stringResource(R.string.ya_tolak),
            destructive = true,
            onConfirm = { vm.verifikasi("DITOLAK") },
            onDismiss = { confirmTolak = false },
        )
    }
    if (confirmBatal) {
        ConfirmDialog(
            title = stringResource(R.string.batalkan_pembayaran),
            text = stringResource(R.string.catatan_pembayaran_beserta_buktinya_akan_dihapus),
            confirmLabel = stringResource(R.string.ya_batalkan),
            destructive = true,
            onConfirm = { vm.batalkan(onDeleted) },
            onDismiss = { confirmBatal = false },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_pembayaran), onBack = onBack) { padding ->
        val item = state.item
        when {
            state.loading && item == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && item == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(pembayaranId) }) }
            item != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.nama_usaha ?: stringResource(R.string.tagihan, item.id_pembayaran), style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${item.nama_event ?: "Event"} · Lapak ${item.kode_lapak ?: "-"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusBadge(status = item.status)
                }
                Text(
                    formatRupiah(item.jumlah),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )

                val perluBayar = item.status == "BELUM_BAYAR" || item.status == "DITOLAK"
                if (perluBayar) {
                    if (item.status == "DITOLAK") {
                        ErrorBanner(stringResource(R.string.bukti_pembayaran_sebelumnya_ditolak_admin_silaka))
                    }
                    QrisCard(
                        gambarUrl = state.qris?.gambar_url ?: state.qris?.qris_gambar_url,
                        kodeQris = state.qris?.kode_qris ?: item.kode_qris,
                        jumlah = state.qris?.jumlah ?: item.jumlah,
                        instruksi = state.qris?.instruksi.orEmpty(),
                    )
                }

                SectionCard(title = stringResource(R.string.rincian_pembayaran)) {
                    InfoRow(stringResource(R.string.id_pembayaran), "#${item.id_pembayaran}")
                    InfoRow(stringResource(R.string.id_pendaftaran), "#${item.id_pendaftaran}")
                    InfoRow(stringResource(R.string.nama_tenant), item.nama_tenant)
                    InfoRow(stringResource(R.string.nama_usaha), item.nama_usaha)
                    InfoRow(stringResource(R.string.jenis_usaha), item.jenis_usaha)
                    InfoRow(stringResource(R.string.event), item.nama_event)
                    InfoRow(stringResource(R.string.kode_lapak), item.kode_lapak)
                    InfoRow(stringResource(R.string.jumlah), formatRupiah(item.jumlah))
                    InfoRow(stringResource(R.string.kode_qris), item.kode_qris)
                    InfoRow(stringResource(R.string.status), statusLabel(item.status))
                    InfoRow(stringResource(R.string.tanggal_bayar), item.tgl_bayar?.let { formatTanggal(it) } ?: "-")
                    InfoRow(stringResource(R.string.diverifikasi), item.verified_at?.let { formatTanggal(it) } ?: "-")
                    InfoRow(stringResource(R.string.dibuat_2), formatTanggal(item.created_at))
                }

                SectionCard(title = stringResource(R.string.bukti_pembayaran)) {
                    if (item.bukti_bayar.isNullOrBlank()) {
                        Text(
                            stringResource(R.string.belum_ada_bukti_pembayaran_yang_diunggah),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(stringResource(R.string.berkas, item.bukti_bayar.substringAfterLast('/')), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        OutlinedButton(
                            onClick = { vm.unduhBukti(context) },
                            enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                            Text(if (state.localBukti != null) stringResource(R.string.unduh_ulang_bukti) else stringResource(R.string.lihat_bukti_pembayaran))
                        }
                        val local = state.localBukti
                        if (local != null) {
                            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                            LocalFilePreview(file = local, title = stringResource(R.string.pratinjau_bukti_pembayaran))
                        }
                    }
                }

                if (isTenant && item.status != "LUNAS") {
                    SectionCard(title = if (item.bukti_bayar.isNullOrBlank()) stringResource(R.string.unggah_bukti_pembayaran) else stringResource(R.string.ganti_bukti_pembayaran)) {
                        Text(
                            stringResource(R.string.format_jpg_png_atau_pdf_maksimal_5_mb_setelah_di),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        FilePickerButton(
                            label = stringResource(R.string.pilih_berkas_bukti),
                            pickedName = state.buktiPicked?.name,
                            onClick = pickBukti,
                            onClear = { vm.clearPicked() },
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        PrimaryActionButton(
                            text = if (item.bukti_bayar.isNullOrBlank()) stringResource(R.string.kirim_bukti_pembayaran) else stringResource(R.string.kirim_ulang_bukti),
                            loading = state.uploading,
                            enabled = state.buktiPicked != null,
                            onClick = { vm.uploadBukti(context) },
                        )
                    }
                }

                if (isAdmin && item.status == "MENUNGGU_VERIFIKASI") {
                    SectionCard(title = stringResource(R.string.verifikasi_pembayaran)) {
                        Text(
                            stringResource(R.string.periksa_kesesuaian_bukti_dengan_jumlah_tagihan_p, formatRupiah(item.jumlah)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { confirmLunas = true },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(stringResource(R.string.setujui_lunas)) }
                            OutlinedButton(
                                onClick = { confirmTolak = true },
                                enabled = !state.busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(stringResource(R.string.tolak), color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }

                if (item.status == "LUNAS") {
                    SectionCard(title = stringResource(R.string.dokumen_pdf)) {
                        if (item.id_dokumen != null) {
                            Text(
                                stringResource(R.string.dokumen_gabungan_sudah_diterbitkan_dokumen_buka, item.id_dokumen),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                            PrimaryActionButton(
                                text = stringResource(R.string.lihat_dokumen),
                                onClick = { onOpenDokumen(item.id_dokumen) },
                            )
                        } else if (isTenant) {
                            Text(
                                stringResource(R.string.pembayaran_sudah_lunas_terbitkan_dokumen_pdf_gab),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                            PrimaryActionButton(
                                text = stringResource(R.string.terbitkan_dokumen),
                                loading = state.issuing,
                                onClick = {
                                    vm.terbitkanDokumen(context) { dokumenId -> onOpenDokumen(dokumenId) }
                                },
                            )
                        } else {
                            Text(
                                stringResource(R.string.dokumen_belum_diterbitkan_dokumen_diterbitkan_ol),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                if (item.status != "LUNAS" && (isTenant || isAdmin)) {
                    OutlinedButton(
                        onClick = { confirmBatal = true },
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                        Text(stringResource(R.string.batalkan_pembayaran_2), color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}

@Composable
private fun QrisCard(
    gambarUrl: String?,
    kodeQris: String?,
    jumlah: Int,
    instruksi: List<String>,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_14dp)), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                Text(stringResource(R.string.pembayaran_qris), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            if (!gambarUrl.isNullOrBlank()) {
                RemoteImage(
                    url = gambarUrl,
                    contentDescription = stringResource(R.string.gambar_qris_pembayaran),
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_240dp)),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_120dp)),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            stringResource(R.string.admin_belum_mengunggah_gambar_qris_ngunakan_kode),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(dimensionResource(R.dimen.ukuran_12dp)),
                        )
                    }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            Text(stringResource(R.string.nominal_tagihan), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatRupiah(jumlah), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
            Text(stringResource(R.string.kode_qris_2, kodeQris ?: "-"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            if (instruksi.isNotEmpty()) {
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_6dp))) {
                    instruksi.forEachIndexed { index, teks ->
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_22dp)),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                            Text(teks, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrisScreen(onBack: () -> Unit) {
    val vm = appViewModel { QrisViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    LaunchedEffect(Unit) { vm.load() }

    val pickGambar = rememberFilePicker(arrayOf("image/jpeg", "image/png")) { picked ->
        vm.onGambarPicked(picked)
    }

    ScreenScaffold(title = stringResource(R.string.kode_qris), onBack = onBack) { padding ->
        when {
            state.loading && state.qris == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && state.qris == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load() }) }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                SectionCard(title = stringResource(R.string.qris_aktif)) {
                    if (state.hasAktif) {
                        RemoteImage(
                            url = state.qris?.gambar_url,
                            contentDescription = stringResource(R.string.gambar_qris_aktif),
                            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_260dp)),
                            contentScale = ContentScale.Fit,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                        InfoRow(stringResource(R.string.kode_qris), state.qris?.kode_qris)
                        InfoRow(stringResource(R.string.diperbarui), state.qris?.updated_at?.let { formatTanggal(it) } ?: state.qris?.created_at?.let { formatTanggal(it) })
                    } else {
                        EmptyView(message = stringResource(R.string.belum_ada_gambar_qris_aktif_unggah_gambar_qris_p))
                    }
                }
                SectionCard(title = stringResource(R.string.ganti_gambar_qris)) {
                    Text(
                        stringResource(R.string.gambar_qris_yang_valid_jpg_png_maks_5_mb_akan_me),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = state.kodeQris,
                        onValueChange = { vm.setKode(it) },
                        label = stringResource(R.string.kode_qris_opsional),
                        hint = stringResource(R.string.misal_qris_bazarslot),
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    FilePickerButton(
                        label = stringResource(R.string.pilih_gambar_qris_jpg_png),
                        pickedName = state.picked?.name,
                        onClick = pickGambar,
                        onClear = { vm.clearPicked() },
                        helperText = stringResource(R.string.format_jpg_atau_png_maksimal_5_mb),
                        error = state.pickedError,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    PrimaryActionButton(
                        text = stringResource(R.string.unggah_ganti_qris),
                        loading = state.saving,
                        enabled = state.picked != null,
                        onClick = { vm.upload(context) },
                    )
                }
            }
        }
    }
}
