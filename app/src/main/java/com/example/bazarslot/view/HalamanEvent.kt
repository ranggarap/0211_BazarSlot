package com.example.bazarslot.view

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DateField
import com.example.bazarslot.view.DropdownField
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
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.view.rememberFilePicker
import com.example.bazarslot.viewmodel.EventDetailViewModel
import com.example.bazarslot.viewmodel.EventFormViewModel
import com.example.bazarslot.viewmodel.EventListViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun EventListScreen(
    isAdmin: Boolean,
    bottomBar: @Composable () -> Unit,
    onOpenEvent: (Int) -> Unit,
    onOpenLapakGrid: (Int) -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (Int) -> Unit,
) {
    val vm = appViewModel { EventListViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.load() }

    val statusOptions = if (isAdmin) {
        listOf("" to stringResource(R.string.semua), "DRAFT" to stringResource(R.string.draf), "PUBLISHED" to stringResource(R.string.dibuka), "CLOSED" to stringResource(R.string.ditutup))
    } else {
        listOf("" to stringResource(R.string.semua), "PUBLISHED" to stringResource(R.string.dibuka))
    }

    ScreenScaffold(
        title = stringResource(R.string.daftar_event),
        bottomBar = bottomBar,
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(onClick = onAddEvent) {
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
            emptyMessage = if (isAdmin) stringResource(R.string.belum_ada_event_tekan_tambah_untuk_membuat_event)
            else stringResource(R.string.belum_ada_event_yang_dibuka_untuk_pendaftaran),
            modifier = Modifier.padding(padding),
            itemKey = { it.id_event },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nama_event_atau_lokasi),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                    )
                    StatusFilterChips(
                        options = statusOptions,
                        selected = state.status,
                        onSelect = { vm.setStatus(it.orEmpty()) },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DateField(
                            label = stringResource(R.string.tanggal_berlangsung_opsional),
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
                    if (!state.list.loading && state.list.error == null && state.list.items.isNotEmpty()) {
                        Text(
                            "${state.list.total} event ditemukan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
        ) { event ->
            EventCard(
                event = event,
                isAdmin = isAdmin,
                onOpen = { onOpenEvent(event.id_event) },
                onOpenLapak = { onOpenLapakGrid(event.id_event) },
                onEdit = { onEditEvent(event.id_event) },
            )
        }
    }
}

@Composable
fun EventCard(
    event: EventDto,
    isAdmin: Boolean,
    onOpen: () -> Unit,
    onOpenLapak: () -> Unit,
    onEdit: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column {
            if (!event.banner_url.isNullOrBlank()) {
                RemoteImage(
                    url = event.banner_url,
                    contentDescription = stringResource(R.string.banner, event.nama_event),
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_140dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        event.nama_event,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                    StatusBadge(status = event.status)
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                MetaLine(Icons.Default.CalendarMonth, "${formatTanggal(event.tgl_mulai)} s.d. ${formatTanggal(event.tgl_selesai)}")
                MetaLine(Icons.Default.Place, event.lokasi)
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        formatRupiah(event.biaya_sewa) + stringResource(R.string.lapak_2),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        stringResource(R.string.tersedia_dari_lapak, event.jumlah_lapak_tersedia ?: 0, event.jumlah_lapak ?: event.kuota),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onOpenLapak) {
                        Icon(Icons.Default.GridView, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                        Text(stringResource(R.string.lihat_lapak))
                    }
                    if (isAdmin && onEdit != null) {
                        TextButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.ubah))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetaLine(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.padding(vertical = dimensionResource(R.dimen.ukuran_2dp)), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun EventDetailScreen(
    eventId: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onOpenLapakGrid: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel(key = "event_detail_$eventId") { EventDetailViewModel(it.repository) }
    val state by vm.state.collectAsState()
    LaunchedEffect(eventId) { vm.load(eventId) }

    var confirmDelete by remember { mutableStateOf(false) }
    var pendingStatus by remember { mutableStateOf<String?>(null) }

    if (confirmDelete) {
        ConfirmDialog(
            title = stringResource(R.string.hapus_event),
            text = stringResource(R.string.event_yang_dihapus_tidak_dapat_dikembalikan_even),
            confirmLabel = stringResource(R.string.ya_hapus),
            destructive = true,
            onConfirm = { vm.delete(onDeleted) },
            onDismiss = { confirmDelete = false },
        )
    }
    pendingStatus?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.ubah_status_event),
            text = stringResource(R.string.status_event_akan_diubah_menjadi, statusLabel(target)),
            confirmLabel = stringResource(R.string.ya_ubah),
            onConfirm = {
                vm.updateStatus(target)
                pendingStatus = null
            },
            onDismiss = { pendingStatus = null },
        )
    }

    ScreenScaffold(title = stringResource(R.string.detail_event), onBack = onBack) { padding ->
        val event = state.event
        when {
            state.loading && event == null -> LoadingView(modifier = Modifier.padding(padding))
            state.error != null && event == null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.error!!, onRetry = { vm.load(eventId) }) }
            event != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
            ) {
                if (!event.banner_url.isNullOrBlank()) {
                    RemoteImage(
                        url = event.banner_url,
                        contentDescription = stringResource(R.string.banner, event.nama_event),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_180dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
                Row(verticalAlignment = Alignment.Top) {
                    Text(event.nama_event, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                    StatusBadge(status = event.status)
                }
                SectionCard(title = stringResource(R.string.informasi_event)) {
                    InfoRow(stringResource(R.string.deskripsi), event.deskripsi)
                    InfoRow(stringResource(R.string.tanggal_mulai), formatTanggal(event.tgl_mulai))
                    InfoRow(stringResource(R.string.tanggal_selesai), formatTanggal(event.tgl_selesai))
                    InfoRow(stringResource(R.string.lokasi), event.lokasi)
                    InfoRow(stringResource(R.string.kuota), "${event.kuota} lapak")
                    InfoRow(stringResource(R.string.biaya_sewa), formatRupiah(event.biaya_sewa))
                    InfoRow(stringResource(R.string.jumlah_lapak), "${event.jumlah_lapak ?: 0} lapak terdaftar")
                    InfoRow(stringResource(R.string.lapak_tersedia), "${event.jumlah_lapak_tersedia ?: 0} lapak")
                }
                if (isAdmin) {
                    SectionCard(title = stringResource(R.string.ubah_status)) {
                        Text(
                            stringResource(R.string.pilih_status_event_status_draf_tidak_dapat_dipil),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)), modifier = Modifier.fillMaxWidth()) {
                            listOf("DRAFT", "PUBLISHED", "CLOSED").forEach { status ->
                                val selected = event.status == status
                                if (selected) {
                                    Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) { Text(statusLabel(status)) }
                                } else {
                                    OutlinedButton(onClick = { pendingStatus = status }, enabled = !state.busy, modifier = Modifier.weight(1f)) {
                                        Text(statusLabel(status))
                                    }
                                }
                            }
                        }
                    }
                }
                PrimaryActionButton(
                    text = stringResource(R.string.lihat_grid_lapak),
                    onClick = { onOpenLapakGrid(event.id_event) },
                )
                if (isAdmin) {
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { onEdit(event.id_event) },
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.ubah))
                        }
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.weight(1f),
                            enabled = !state.busy,
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}

@Composable
fun EventFormScreen(
    editId: Int,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
) {
    val vm = appViewModel(key = "event_form_$editId") { EventFormViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(editId) { vm.init(editId) }

    val pickBanner = rememberFilePicker(arrayOf("image/jpeg", "image/png")) { picked ->
        vm.onBannerPicked(picked)
    }

    ScreenScaffold(title = if (editId > 0) stringResource(R.string.ubah_event) else stringResource(R.string.tambah_event), onBack = onBack) { padding ->
        when {
            state.loading -> LoadingView(modifier = Modifier.padding(padding))
            state.loadError != null -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { ErrorView(message = state.loadError!!, onRetry = { vm.init(editId) }) }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.ukuran_14dp)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
            ) {
                if (state.generalError != null) {
                    com.example.bazarslot.view.ErrorBanner(state.generalError)
                }
                AppTextField(
                    value = state.namaEvent,
                    onValueChange = { v -> vm.update { it.copy(namaEvent = v) } },
                    label = stringResource(R.string.nama_event),
                    error = state.fieldErrors["nama_event"],
                )
                AppTextField(
                    value = state.deskripsi,
                    onValueChange = { v -> vm.update { it.copy(deskripsi = v) } },
                    label = stringResource(R.string.deskripsi),
                    error = state.fieldErrors["deskripsi"],
                    singleLine = false,
                    minLines = 3,
                )
                DateField(
                    label = stringResource(R.string.tanggal_mulai),
                    value = state.tglMulai,
                    onValueChange = { v -> vm.update { it.copy(tglMulai = v) } },
                    error = state.fieldErrors["tgl_mulai"],
                )
                DateField(
                    label = stringResource(R.string.tanggal_selesai),
                    value = state.tglSelesai,
                    onValueChange = { v -> vm.update { it.copy(tglSelesai = v) } },
                    error = state.fieldErrors["tgl_selesai"],
                )
                AppTextField(
                    value = state.lokasi,
                    onValueChange = { v -> vm.update { it.copy(lokasi = v) } },
                    label = stringResource(R.string.lokasi),
                    error = state.fieldErrors["lokasi"],
                )
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
                    AppTextField(
                        value = state.kuota,
                        onValueChange = { v -> vm.update { it.copy(kuota = v.filter { c -> c.isDigit() }) } },
                        label = stringResource(R.string.kuota_lapak),
                        error = state.fieldErrors["kuota"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                    AppTextField(
                        value = state.biayaSewa,
                        onValueChange = { v -> vm.update { it.copy(biayaSewa = v.filter { c -> c.isDigit() }) } },
                        label = stringResource(R.string.biaya_sewa_rp),
                        error = state.fieldErrors["biaya_sewa"],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (state.biayaSewa.toIntOrNull() != null) {
                    Text(
                        stringResource(R.string.biaya_sewa_2, formatRupiah(state.biayaSewa.toIntOrNull())),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                DropdownField(
                    label = stringResource(R.string.status),
                    options = listOf("DRAFT" to stringResource(R.string.draf), "PUBLISHED" to stringResource(R.string.dibuka), "CLOSED" to stringResource(R.string.ditutup)),
                    selectedValue = state.status,
                    onSelect = { v -> vm.update { it.copy(status = v) } },
                    error = state.fieldErrors["status"],
                )
                if (!state.bannerUrl.isNullOrBlank() && state.bannerPicked == null) {
                    Text(stringResource(R.string.banner_saat_ini), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    RemoteImage(
                        url = state.bannerUrl,
                        contentDescription = stringResource(R.string.banner_event_saat_ini),
                        modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_140dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
                FilePickerButton(
                    label = stringResource(R.string.pilih_banner_jpg_png_maks_5_mb),
                    pickedName = state.bannerPicked?.name,
                    onClick = pickBanner,
                    onClear = { vm.update { it.copy(bannerPicked = null) } },
                    helperText = stringResource(R.string.banner_bersifat_opsional_format_jpg_atau_png_mak),
                    error = state.fieldErrors["banner"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                PrimaryActionButton(
                    text = if (editId > 0) stringResource(R.string.simpan_perubahan) else stringResource(R.string.simpan_event),
                    loading = state.saving,
                    onClick = {
                        vm.save(context) { onSaved(if (editId > 0) editId else -1) }
                    },
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
        }
    }
}
