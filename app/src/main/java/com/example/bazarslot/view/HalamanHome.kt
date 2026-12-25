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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.modeldata.PendaftaranTerbaru
import com.example.bazarslot.modeldata.SummaryDto
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.viewmodel.HomeViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

private fun Map<String, Int>?.n(key: String): Int = this?.get(key) ?: 0

@Composable
fun HomeScreen(
    bottomBar: @Composable () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenPendaftaranList: () -> Unit,
    onOpenPendaftaran: (Int) -> Unit,
    onOpenBayar: () -> Unit,
    onOpenProduk: () -> Unit,
    onOpenDokumen: () -> Unit,
    onOpenQris: () -> Unit,
    onOpenAkun: () -> Unit,
    onOpenLaporan: () -> Unit,
) {
    val vm = appViewModel { HomeViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val user by SessionManager.user.collectAsState()
    val isAdmin = user?.role == "ADMIN"

    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(
        title = stringResource(R.string.beranda),
        actions = {
            IconButton(onClick = { vm.load() }) {
                Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.muat_ulang_ringkasan))
            }
        },
        bottomBar = bottomBar,
    ) { padding ->
        when {
            state.loading && state.summary == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && state.summary == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load() }) }
            else -> {
                val summary = state.summary ?: SummaryDto()
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(dimensionResource(R.dimen.ukuran_14dp)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
                ) {
                    item { GreetingCard(nama = user?.nama.orEmpty(), role = user?.role.orEmpty(), namaUsaha = user?.nama_usaha) }
                    if (state.error != null) {
                        item { Text(stringResource(R.string.gagal_menyegarkan, state.error.orEmpty()), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    }
                    if (isAdmin) {
                        item { AdminSummary(summary) }
                        item {
                            SectionCard(title = stringResource(R.string.pintasan_admin)) {
                                ShortcutRow(Icons.Default.QrCode2, stringResource(R.string.kelola_qris), stringResource(R.string.gambar_qris_aktif_untuk_tagihan_tenant), onOpenQris)
                                ShortcutRow(Icons.Default.ManageAccounts, stringResource(R.string.kelola_akun), stringResource(R.string.cari_akun_ubah_peran_atau_status), onOpenAkun)
                                ShortcutRow(Icons.Default.BarChart, stringResource(R.string.laporan_pendaftaran), stringResource(R.string.rekap_pendaftaran_per_status_dan_pdf), onOpenLaporan)
                                ShortcutRow(Icons.Default.Event, stringResource(R.string.kelola_event), stringResource(R.string.tambah_ubah_dan_atur_status_event), onOpenEvents)
                                ShortcutRow(Icons.Default.Assignment, stringResource(R.string.pendaftaran), stringResource(R.string.verifikasi_pendaftaran_tenant), onOpenPendaftaranList, showDivider = false)
                            }
                        }
                    } else {
                        item { TenantSummary(summary, onOpenEvents, onOpenPendaftaranList, onOpenBayar) }
                        item {
                            SectionCard(title = stringResource(R.string.pintasan_tenant)) {
                                ShortcutRow(Icons.Default.EventAvailable, stringResource(R.string.cari_event_lapak), stringResource(R.string.lihat_event_dibuka_dan_pilih_lapak), onOpenEvents)
                                ShortcutRow(Icons.Default.Payments, stringResource(R.string.pembayaran_saya), stringResource(R.string.pindai_qris_unggah_bukti_terbitkan_dokumen), onOpenBayar)
                                ShortcutRow(Icons.Default.Inventory2, stringResource(R.string.produk_saya), stringResource(R.string.kelola_produk_yang_dijual), onOpenProduk)
                                ShortcutRow(Icons.Default.Description, stringResource(R.string.dokumen_saya), stringResource(R.string.pratinjau_bagikan_dan_terbitkan_ulang_pdf), onOpenDokumen, showDivider = false)
                            }
                        }
                    }
                    val terbaru = summary.pendaftaran_terbaru.orEmpty()
                    if (terbaru.isNotEmpty()) {
                        item {
                            Text(
                                if (isAdmin) stringResource(R.string.pendaftaran_terbaru) else stringResource(R.string.pendaftaran_saya),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = dimensionResource(R.dimen.ukuran_4dp)),
                            )
                        }
                        items(terbaru, key = { it.id_pendaftaran }) { item ->
                            PendaftaranTerbaruCard(item) { onOpenPendaftaran(item.id_pendaftaran) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GreetingCard(nama: String, role: String, namaUsaha: String?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_18dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_18dp))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.halo, nama),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(status = role, label = statusLabel(role))
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            Text(
                if (role == "ADMIN") stringResource(R.string.pantau_event_lapak_pendaftaran_dan_pembayaran_ba)
                else stringResource(R.string.kelola_pendaftaran_lapak_pembayaran_qris_dan_pro, namaUsaha ?: "Anda"),
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun AdminSummary(summary: SummaryDto) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Event,
                label = stringResource(R.string.event),
                value = summary.events?.total?.toString() ?: "0",
                detail = stringResource(R.string.draf_dibuka_ditutup, summary.events?.per_status.n("DRAFT"), summary.events?.per_status.n("PUBLISHED"), summary.events?.per_status.n("CLOSED")),
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Storefront,
                label = stringResource(R.string.lapak),
                value = summary.lapak?.total?.toString() ?: "0",
                detail = stringResource(R.string.tersedia_dipesan_dibayar, summary.lapak?.per_status.n("TERSEDIA"), summary.lapak?.per_status.n("DIPESAN"), summary.lapak?.per_status.n("DIBAYAR")),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Assignment,
                label = stringResource(R.string.pendaftaran),
                value = summary.pendaftaran?.total?.toString() ?: "0",
                detail = stringResource(R.string.menunggu_diterima_ditolak, summary.pendaftaran?.per_status.n("MENUNGGU"), summary.pendaftaran?.per_status.n("DITERIMA"), summary.pendaftaran?.per_status.n("DITOLAK")),
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Payments,
                label = stringResource(R.string.pembayaran),
                value = summary.pembayaran?.total?.toString() ?: "0",
                detail = stringResource(R.string.lunas_menunggu_verifikasi, summary.pembayaran?.per_status.n("LUNAS"), summary.pembayaran?.per_status.n("MENUNGGU_VERIFIKASI")),
            )
        }
        SectionCard(title = stringResource(R.string.pendapatan_data_lain)) {
            StatLine(stringResource(R.string.total_pendapatan_lunas), formatRupiah(summary.pembayaran?.total_pendapatan ?: 0))
            StatLine(
                stringResource(R.string.pengguna),
                "${summary.pengguna?.total ?: 0} akun (${summary.pengguna?.admin ?: 0} Admin, ${summary.pengguna?.tenant ?: 0} Tenant)",
            )
            StatLine(stringResource(R.string.produk_tenant), summary.produk?.total?.toString() ?: "0")
            StatLine(stringResource(R.string.dokumen_terbit), summary.dokumen?.total?.toString() ?: "0")
            StatLine(stringResource(R.string.belum_bayar_ditolak), "${summary.pembayaran?.per_status.n("BELUM_BAYAR")} / ${summary.pembayaran?.per_status.n("DITOLAK")}")
        }
    }
}

@Composable
private fun TenantSummary(
    summary: SummaryDto,
    onOpenEvents: () -> Unit,
    onOpenPendaftaranList: () -> Unit,
    onOpenBayar: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.EventAvailable,
                label = stringResource(R.string.event_tersedia),
                value = summary.event_tersedia?.toString() ?: "0",
                detail = stringResource(R.string.event_published_yang_dapat_didaftari),
                onClick = onOpenEvents,
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Storefront,
                label = stringResource(R.string.lapak_tersedia),
                value = summary.lapak_tersedia?.toString() ?: "0",
                detail = stringResource(R.string.lapak_tersedia_di_seluruh_event),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Assignment,
                label = stringResource(R.string.pendaftaran),
                value = summary.pendaftaran?.total?.toString() ?: "0",
                detail = stringResource(R.string.menunggu_diterima_ditolak, summary.pendaftaran?.per_status.n("MENUNGGU"), summary.pendaftaran?.per_status.n("DITERIMA"), summary.pendaftaran?.per_status.n("DITOLAK")),
                onClick = onOpenPendaftaranList,
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Payments,
                label = stringResource(R.string.pembayaran),
                value = summary.pembayaran?.total?.toString() ?: "0",
                detail = stringResource(R.string.belum_bayar_menunggu_verifikasi_lunas, summary.pembayaran?.per_status.n("BELUM_BAYAR"), summary.pembayaran?.per_status.n("MENUNGGU_VERIFIKASI"), summary.pembayaran?.per_status.n("LUNAS")),
                onClick = onOpenBayar,
            )
        }
        SectionCard(title = stringResource(R.string.ringkasan_usaha)) {
            StatLine(stringResource(R.string.total_dibayar_lunas), formatRupiah(summary.pembayaran?.total_dibayar ?: 0))
            StatLine(stringResource(R.string.pendaftaran_ditolak), summary.pendaftaran?.per_status.n("DITOLAK").toString())
            StatLine(stringResource(R.string.produk), summary.produk?.total?.toString() ?: "0")
            StatLine(stringResource(R.string.dokumen), summary.dokumen?.total?.toString() ?: "0")
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    label: String,
    value: String,
    detail: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_2dp)))
            Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = MaterialTheme.typography.labelSmall.lineHeight)
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.ukuran_4dp)),
        verticalAlignment = Alignment.Top,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ShortcutRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showDivider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = dimensionResource(R.dimen.ukuran_10dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_38dp))
                    .padding(dimensionResource(R.dimen.ukuran_2dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_24dp)))
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (showDivider) {
            androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
        }
    }
}

@Composable
private fun PendaftaranTerbaruCard(item: PendaftaranTerbaru, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Row(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.nama_usaha, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_2dp)))
                Text(
                    listOfNotNull(item.nama_event, item.kode_lapak?.let { stringResource(R.string.lapak_3, it) }, item.nama_tenant?.let { stringResource(R.string.oleh, it) })
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.diajukan, formatTanggal(item.created_at)) +
                        (item.status_pembayaran?.let { stringResource(R.string.bayar, statusLabel(it)) } ?: ""),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
            StatusBadge(status = item.status)
        }
    }
}
