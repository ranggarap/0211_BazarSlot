package com.example.bazarslot.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bazarslot.modeldata.LapakDto
import com.example.bazarslot.modeldata.PetaBlok
import com.example.bazarslot.modeldata.PetaLapakItem
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DropdownField
import com.example.bazarslot.view.EmptyView
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.FilePickerButton
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.RemoteImage
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SecondaryActionButton
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.view.rememberFilePicker
import com.example.bazarslot.view.statusColors
import com.example.bazarslot.viewmodel.LapakDetailViewModel
import com.example.bazarslot.viewmodel.LapakFormViewModel
import com.example.bazarslot.viewmodel.LapakGridViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun LapakGridScreen(
    eventId: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onOpenLapak: (Int) -> Unit,
    onAddLapak: (Int) -> Unit,
) {
    val vm = appViewModel(key = "lapak_grid_$eventId") { LapakGridViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(eventId) { vm.init(eventId) }

    ScreenScaffold(
        title = stringResource(R.string.grid_lapak),
        onBack = onBack,
        floatingActionButton = {
            if (isAdmin && eventId > 0) {
                ExtendedFloatingActionButton(onClick = { onAddLapak(eventId) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                    Text(stringResource(R.string.lapak))
                }
            }
        },
    ) { padding ->
        when {
            state.loading && state.peta.isEmpty() -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && state.peta.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load() }) }
            else -> {
                val filtered = state.filteredPeta
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(dimensionResource(R.dimen.ukuran_14dp)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
                ) {
                    item(key = "header") {
                        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                            state.event?.let { event ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                event.nama_event,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.weight(1f),
                                            )
                                            StatusBadge(status = event.status)
                                        }
                                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                                        Text(
                                            "${formatTanggal(event.tgl_mulai)} s.d. ${formatTanggal(event.tgl_selesai)} · ${event.lokasi}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Text(
                                            stringResource(R.string.kuota_lapak_biaya, event.kuota, formatRupiah(event.biaya_sewa)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                                SummaryPill(stringResource(R.string.tersedia), state.ringkasanStatus["TERSEDIA"] ?: 0, Modifier.weight(1f))
                                SummaryPill(stringResource(R.string.dipesan), state.ringkasanStatus["DIPESAN"] ?: 0, Modifier.weight(1f))
                                SummaryPill(stringResource(R.string.dibayar), state.ringkasanStatus["DIBAYAR"] ?: 0, Modifier.weight(1f))
                            }
                            AppTextField(
                                value = state.search,
                                onValueChange = { vm.setSearch(it) },
                                label = stringResource(R.string.cari_kode_lapak_misal_a01),
                            )
                            if (state.blokList.size > 1) {
                                StatusFilterChips(
                                    options = listOf("" to stringResource(R.string.semua_blok)) + state.blokList.map { it to stringResource(R.string.blok, it) },
                                    selected = state.blokFilter,
                                    onSelect = { vm.setBlokFilter(it.orEmpty()) },
                                )
                            }
                            StatusFilterChips(
                                options = listOf(
                                    "" to stringResource(R.string.semua_status),
                                    "TERSEDIA" to stringResource(R.string.tersedia),
                                    "DIPESAN" to stringResource(R.string.dipesan),
                                    "DIBAYAR" to stringResource(R.string.dibayar),
                                ),
                                selected = state.statusFilter,
                                onSelect = { vm.setStatusFilter(it.orEmpty()) },
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                                AppTextField(
                                    value = state.minBiaya,
                                    onValueChange = { vm.setMinBiaya(it) },
                                    label = stringResource(R.string.biaya_min_rp),
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f),
                                )
                                AppTextField(
                                    value = state.maxBiaya,
                                    onValueChange = { vm.setMaxBiaya(it) },
                                    label = stringResource(R.string.biaya_maks_rp),
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (!state.denahUrl.isNullOrBlank()) {
                                SectionCard(title = stringResource(R.string.denah_referensi)) {
                                    RemoteImage(
                                        url = state.denahUrl,
                                        contentDescription = stringResource(R.string.denah_referensi_lokasi_bazar),
                                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_170dp)),
                                    )
                                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_14dp)))
                                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                                        Text(
                                            stringResource(R.string.denah_hanya_referensi_visual_posisi_lapak_mengik),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (filtered.isEmpty()) {
                        item(key = "empty") {
                            EmptyView(
                                message = if (state.peta.isEmpty()) stringResource(R.string.event_ini_belum_memiliki_lapak)
                                else stringResource(R.string.tidak_ada_lapak_yang_sesuai_dengan_filter),
                            )
                        }
                    }
                    items(filtered, key = { it.blok }) { blok ->
                        BlokSection(blok = blok, onOpenLapak = onOpenLapak)
                    }
                    item(key = "bottom_space") { Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_70dp))) }
                }
            }
        }
    }
}

@Composable
private fun SummaryPill(label: String, count: Int, modifier: Modifier = Modifier) {
    val bg = when (label) {
        stringResource(R.string.tersedia) -> MaterialTheme.colorScheme.primaryContainer
        stringResource(R.string.dipesan) -> com.example.bazarslot.ui.theme.AmberContainer
        else -> com.example.bazarslot.ui.theme.BlueContainer
    }
    val fg = when (label) {
        stringResource(R.string.tersedia) -> MaterialTheme.colorScheme.onPrimaryContainer
        stringResource(R.string.dipesan) -> com.example.bazarslot.ui.theme.AmberOnContainer
        else -> com.example.bazarslot.ui.theme.BlueOnContainer
    }
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = bg)) {
        Column(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.ukuran_8dp), horizontal = dimensionResource(R.dimen.ukuran_6dp)), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}

@Composable
private fun BlokSection(blok: PetaBlok, onOpenLapak: (Int) -> Unit) {
    val lapakList = blok.lapak.orEmpty()
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.blok_2, blok.blok), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                Text("${lapakList.size} lapak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            lapakList.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.ukuran_4dp)),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)),
                ) {
                    rowItems.forEach { item ->
                        LapakCell(item = item, modifier = Modifier.weight(1f)) { onOpenLapak(item.id_lapak) }
                    }
                    repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun LapakCell(item: PetaLapakItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val (bg, fg) = statusColors(item.status)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.ukuran_10dp), horizontal = dimensionResource(R.dimen.ukuran_4dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(item.kode_lapak, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
        Text(
            statusLabel(item.status),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
fun LapakDetailScreen(
    lapakId: Int,
    isAdmin: Boolean,
    isTenant: Boolean,
    onBack: () -> Unit,
    onRegister: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel(key = "lapak_detail_$lapakId") { LapakDetailViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(lapakId) { vm.load(lapakId) }

    var confirmDelete by remember { mutableStateOf(false) }
    var confirmStatus by remember { mutableStateOf<String?>(null) }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.hapus_lapak),
            text = stringResource(R.string.lapak_hanya_dapat_dihapus_bila_berstatus_tersedi),
            confirmLabel = stringResource(R.string.ya_hapus),
            destructive = true,
            onConfirm = { vm.delete(onDeleted) },
            onDismiss = { confirmDelete = false },
        )
    }
    confirmStatus?.let { target ->
        ConfirmDialog(
            title = if (target == "TERSEDIA") stringResource(R.string.tandai_lapak_tersedia) else stringResource(R.string.tandai_lapak_dipesan),
            text = stringResource(R.string.status_lapak_akan_diubah_manual_menjadi_penandaa, statusLabel(target)),
            confirmLabel = stringResource(R.string.ya_ubah),
            onConfirm = {
                vm.setStatus(target)
                confirmStatus = null
            },
            onDismiss = { confirmStatus = null },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_lapak), onBack = onBack) { padding ->
        val lapak = state.lapak
        when {
            state.loading && lapak == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && lapak == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(lapakId) }) }
            lapak != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                if (!lapak.gambar_url.isNullOrBlank()) {
                    RemoteImage(
                        url = lapak.gambar_url,
                        contentDescription = stringResource(R.string.gambar_denah_lapak, lapak.kode_lapak),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_180dp)),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.lapak_4, lapak.kode_lapak), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.blok_3, lapak.blok ?: "-", lapak.nama_event ?: "Event"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusBadge(status = lapak.status)
                }
                SectionCard(title = stringResource(R.string.data_lapak)) {
                    InfoRow(stringResource(R.string.event), lapak.nama_event)
                    InfoRow(stringResource(R.string.status_event), lapak.status_event?.let { statusLabel(it) })
                    InfoRow(stringResource(R.string.blok_4), lapak.blok)
                    InfoRow(stringResource(R.string.kode_lapak), lapak.kode_lapak)
                    InfoRow(stringResource(R.string.ukuran), lapak.ukuran)
                    InfoRow(stringResource(R.string.biaya_sewa), formatRupiah(lapak.biaya_sewa))
                    InfoRow(stringResource(R.string.fasilitas), lapak.fasilitas)
                    InfoRow(stringResource(R.string.status_lapak), statusLabel(lapak.status))
                }

                if (isTenant) {
                    val bisaDaftar = lapak.status == "TERSEDIA" && (lapak.status_event == "PUBLISHED" || lapak.status_event == null)
                    if (bisaDaftar) {
                        PrimaryActionButton(
                            text = stringResource(R.string.daftar_lapak_ini),
                            onClick = { onRegister(lapak.id_lapak) },
                        )
                        Text(
                            stringResource(R.string.pendaftaran_akan_berstatus_menunggu_sampai_diver),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        ErrorBanner(
                            when {
                                lapak.status_event != null && lapak.status_event != "PUBLISHED" ->
                                    stringResource(R.string.event_ini_berstatus_sehingga_belum_dapat_didafta, statusLabel(lapak.status_event))
                                lapak.status == "DIPESAN" -> stringResource(R.string.lapak_ini_sedang_dipesan_tenant_lain_dan_belum_d)
                                lapak.status == "DIBAYAR" -> stringResource(R.string.lapak_ini_sudah_dibayar_tenant_lain)
                                else -> stringResource(R.string.lapak_ini_tidak_tersedia_untuk_pendaftaran)
                            },
                        )
                    }
                }

                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onEdit(lapak.id_lapak) },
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
                    SectionCard(title = stringResource(R.string.penandaan_manual)) {
                        Text(
                            when (lapak.status) {
                                "DIBAYAR" -> stringResource(R.string.status_dibayar_mengikuti_pembayaran_lunas_dan_ti)
                                "DIPESAN" -> stringResource(R.string.lapak_sedang_dipesan_bila_tidak_ada_pendaftaran)
                                "TERSEDIA" -> stringResource(R.string.tandai_lapak_sebagai_dipesan_secara_manual_bila)
                                else -> stringResource(R.string.aktifkan_kembali_lapak_agar_dapat_dipilih_tenant)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        when (lapak.status) {
                            "TERSEDIA" -> SecondaryActionButton(text = stringResource(R.string.tandai_dipesan), enabled = !state.busy, onClick = { confirmStatus = "DIPESAN" })
                            "DIPESAN" -> SecondaryActionButton(text = stringResource(R.string.tandai_tersedia), enabled = !state.busy, onClick = { confirmStatus = "TERSEDIA" })
                            "NONAKTIF" -> SecondaryActionButton(text = stringResource(R.string.aktifkan_sebagai_tersedia), enabled = !state.busy, onClick = { confirmStatus = "TERSEDIA" })
                        }
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}

@Composable
fun LapakFormScreen(
    eventId: Int,
    editId: Int,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val vm = appViewModel(key = "lapak_form_${eventId}_$editId") { LapakFormViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(eventId, editId) { vm.init(eventId, editId) }

    val pickGambar = rememberFilePicker(arrayOf("image/jpeg", "image/png")) { picked ->
        vm.onGambarPicked(picked)
    }

    ScreenScaffold(title = if (editId > 0) stringResource(R.string.ubah_lapak) else stringResource(R.string.tambah_lapak), onBack = onBack) { padding ->
        when {
            state.loading -> LoadingView(modifier = Modifier.padding(padding))
            state.loadError != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.loadError!!, onRetry = { vm.init(eventId, editId) }) }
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
                if (state.events.isEmpty()) {
                    ErrorBanner(stringResource(R.string.belum_ada_event_buat_event_terlebih_dahulu_sebel))
                }
                DropdownField(
                    label = stringResource(R.string.event),
                    options = state.events.map { it.id_event.toString() to "${it.nama_event} (${statusLabel(it.status)})" },
                    selectedValue = state.idEvent.ifEmpty { null },
                    onSelect = { v -> vm.update { it.copy(idEvent = v) } },
                    error = state.fieldErrors["id_event"],
                )
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
                    AppTextField(
                        value = state.blok,
                        onValueChange = { v -> vm.update { it.copy(blok = v.uppercase()) } },
                        label = stringResource(R.string.blok_4),
                        hint = stringResource(R.string.misal_a),
                        error = state.fieldErrors["blok"],
                        modifier = Modifier.weight(1f),
                    )
                    AppTextField(
                        value = state.kodeLapak,
                        onValueChange = { v -> vm.update { it.copy(kodeLapak = v.uppercase()) } },
                        label = stringResource(R.string.kode_lapak),
                        hint = stringResource(R.string.misal_a01),
                        error = state.fieldErrors["kode_lapak"],
                        modifier = Modifier.weight(1f),
                    )
                }
                AppTextField(
                    value = state.ukuran,
                    onValueChange = { v -> vm.update { it.copy(ukuran = v) } },
                    label = stringResource(R.string.ukuran),
                    hint = stringResource(R.string.misal_3x3_m),
                    error = state.fieldErrors["ukuran"],
                )
                AppTextField(
                    value = state.biayaSewa,
                    onValueChange = { v -> vm.update { it.copy(biayaSewa = v.filter { c -> c.isDigit() }) } },
                    label = stringResource(R.string.biaya_sewa_rp),
                    error = state.fieldErrors["biaya_sewa"],
                    keyboardType = KeyboardType.Number,
                    hint = if (state.isEdit && state.status != "TERSEDIA") stringResource(R.string.biaya_tidak_dapat_diubah_karena_lapak_tidak_bers) else null,
                )
                if (state.biayaSewa.toIntOrNull() != null) {
                    Text(
                        stringResource(R.string.biaya_sewa_2, formatRupiah(state.biayaSewa.toIntOrNull())),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                AppTextField(
                    value = state.fasilitas,
                    onValueChange = { v -> vm.update { it.copy(fasilitas = v) } },
                    label = stringResource(R.string.fasilitas),
                    hint = stringResource(R.string.misal_listrik_meja_kursi),
                    error = state.fieldErrors["fasilitas"],
                    singleLine = false,
                    minLines = 2,
                )
                if (state.isEdit) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.status_lapak_saat_ini), style = MaterialTheme.typography.bodyMedium)
                        StatusBadge(status = state.status)
                    }
                } else {
                    Text(
                        stringResource(R.string.lapak_baru_otomatis_berstatus_tersedia),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (!state.gambarUrl.isNullOrBlank() && state.gambarPicked == null) {
                    Text(stringResource(R.string.gambar_denah_saat_ini), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    RemoteImage(
                        url = state.gambarUrl,
                        contentDescription = stringResource(R.string.gambar_denah_lapak_saat_ini),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_150dp)),
                    )
                }
                FilePickerButton(
                    label = stringResource(R.string.pilih_gambar_denah_jpg_png_maks_5_mb),
                    pickedName = state.gambarPicked?.name,
                    onClick = pickGambar,
                    onClear = { vm.update { it.copy(gambarPicked = null) } },
                    helperText = stringResource(R.string.opsional_gambar_denah_hanya_referensi_visual),
                    error = state.fieldErrors["gambar"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                PrimaryActionButton(
                    text = if (editId > 0) stringResource(R.string.simpan_perubahan) else stringResource(R.string.simpan_lapak),
                    loading = state.saving,
                    onClick = { vm.save(context) { onSaved() } },
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}
