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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.modeldata.UserDto
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ConfirmDialog
import com.example.bazarslot.view.DateField
import com.example.bazarslot.view.EmptyView
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.ErrorView
import com.example.bazarslot.view.InfoRow
import com.example.bazarslot.view.ListStateContent
import com.example.bazarslot.view.LoadingView
import com.example.bazarslot.view.PasswordField
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.view.SectionCard
import com.example.bazarslot.view.StatusBadge
import com.example.bazarslot.view.StatusFilterChips
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.viewmodel.AkunViewModel
import com.example.bazarslot.viewmodel.AuthViewModel
import com.example.bazarslot.viewmodel.LaporanViewModel
import com.example.bazarslot.viewmodel.ProfilViewModel
import com.example.bazarslot.bantuan.formatRupiah
import com.example.bazarslot.bantuan.formatTanggal
import com.example.bazarslot.bantuan.statusLabel
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun ProfilScreen(
    bottomBar: @Composable () -> Unit,
    isAdmin: Boolean,
    onOpenDokumen: () -> Unit,
    onOpenProduk: () -> Unit,
    onOpenQris: () -> Unit,
    onOpenAkun: () -> Unit,
    onOpenLaporan: () -> Unit,
    onEditProfil: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val authVm = appViewModel { AuthViewModel(it.repository, it.tokenStore) }
    val authState by authVm.state.collectAsState()
    val user by SessionManager.user.collectAsState()
    var confirmLogout by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { authVm.refreshProfile() }

    if (confirmLogout) {
        ConfirmDialog(
            title = stringResource(R.string.keluar_dari_akun),
            text = stringResource(R.string.anda_perlu_masuk_kembali_untuk_mengakses_data_to),
            confirmLabel = stringResource(R.string.ya_keluar),
            destructive = true,
            onConfirm = { authVm.logout(onLoggedOut) },
            onDismiss = { confirmLogout = false },
        )
    }

    ScreenScaffold(title = stringResource(R.string.profil), bottomBar = bottomBar) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.ukuran_14dp)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_12dp)),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(dimensionResource(R.dimen.ukuran_18dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Column(Modifier.padding(dimensionResource(R.dimen.ukuran_18dp))) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_34dp)),
                        )
                        Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_12dp)))
                        Column(Modifier.weight(1f)) {
                            Text(
                                user?.nama.orEmpty(),
                                style = MaterialTheme.typography.titleLarge,
                                color = androidx.compose.ui.graphics.Color.White,
                            )
                            Text(
                                user?.email.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                            )
                        }
                        StatusBadge(status = user?.role)
                    }
                    if (!user?.nama_usaha.isNullOrBlank()) {
                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                        Text(
                            stringResource(R.string.usaha, user?.nama_usaha.orEmpty()),
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            SectionCard(title = stringResource(R.string.informasi_akun)) {
                InfoRow(stringResource(R.string.nama_lengkap), user?.nama)
                InfoRow(stringResource(R.string.email), user?.email)
                InfoRow(stringResource(R.string.peran), user?.role?.let { statusLabel(it) })
                InfoRow(stringResource(R.string.no_hp), user?.no_hp)
                if (user?.role == "TENANT") InfoRow(stringResource(R.string.nama_usaha), user?.nama_usaha)
                InfoRow(stringResource(R.string.terdaftar), user?.created_at?.let { formatTanggal(it) })
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                OutlinedButton(onClick = onEditProfil, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                    Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                    Text(stringResource(R.string.ubah_profil_kata_sandi))
                }
            }

            SectionCard(title = if (isAdmin) stringResource(R.string.menu_admin) else stringResource(R.string.menu_tenant)) {
                if (isAdmin) {
                    ShortcutRow(Icons.Default.QrCode2, stringResource(R.string.kelola_qris), stringResource(R.string.atur_gambar_qris_aktif_untuk_tagihan), onOpenQris)
                    ShortcutRow(Icons.Default.ManageAccounts, stringResource(R.string.kelola_akun), stringResource(R.string.cari_akun_ubah_peran_dan_status), onOpenAkun)
                    ShortcutRow(Icons.Default.BarChart, stringResource(R.string.laporan_pendaftaran), stringResource(R.string.rekap_pendaftaran_dan_unduh_pdf), onOpenLaporan)
                    ShortcutRow(Icons.Default.Inventory2, stringResource(R.string.produk_tenant), stringResource(R.string.lihat_dan_cari_produk_yang_dijual), onOpenProduk)
                    ShortcutRow(Icons.Default.Description, stringResource(R.string.dokumen_terbit_2), stringResource(R.string.pratinjau_dokumen_yang_diterbitkan), onOpenDokumen, showDivider = false)
                } else {
                    ShortcutRow(Icons.Default.Inventory2, stringResource(R.string.produk_saya), stringResource(R.string.kelola_produk_yang_dijual), onOpenProduk)
                    ShortcutRow(Icons.Default.Description, stringResource(R.string.dokumen_saya), stringResource(R.string.pratinjau_bagikan_dan_terbitkan_ulang_pdf), onOpenDokumen, showDivider = false)
                }
            }

            PrimaryActionButton(
                text = if (authState.loading) stringResource(R.string.keluar_2) else stringResource(R.string.keluar),
                onClick = { confirmLogout = true },
                enabled = !authState.loading,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
        }
    }
}

@Composable
fun ProfilFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val vm = appViewModel { ProfilViewModel(it.repository, it.tokenStore) }
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) {
        vm.initFromUser()
        vm.refresh()
    }

    ScreenScaffold(title = stringResource(R.string.ubah_profil), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.ukuran_14dp)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
        ) {
            if (state.generalError != null) ErrorBanner(state.generalError)
            SectionCard(title = stringResource(R.string.data_diri)) {
                AppTextField(
                    value = state.nama,
                    onValueChange = { v -> vm.update { it.copy(nama = v) } },
                    label = stringResource(R.string.nama_lengkap),
                    error = state.fieldErrors["nama"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                AppTextField(
                    value = state.email,
                    onValueChange = {},
                    label = stringResource(R.string.email),
                    enabled = false,
                    hint = stringResource(R.string.email_tidak_dapat_diubah),
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                AppTextField(
                    value = state.noHp,
                    onValueChange = { v -> vm.update { it.copy(noHp = v) } },
                    label = stringResource(R.string.nomor_telepon),
                    error = state.fieldErrors["no_hp"],
                    keyboardType = KeyboardType.Phone,
                )
                if (state.isTenant) {
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = state.namaUsaha,
                        onValueChange = { v -> vm.update { it.copy(namaUsaha = v) } },
                        label = stringResource(R.string.nama_usaha),
                        error = state.fieldErrors["nama_usaha"],
                    )
                }
            }

            SectionCard(title = stringResource(R.string.ganti_kata_sandi_opsional)) {
                Text(
                    stringResource(R.string.kosongkan_bagian_ini_bila_hanya_ingin_mengubah_d),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                PasswordField(
                    value = state.passwordLama,
                    onValueChange = { v -> vm.update { it.copy(passwordLama = v) } },
                    label = stringResource(R.string.kata_sandi_lama),
                    error = state.fieldErrors["password_lama"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                PasswordField(
                    value = state.passwordBaru,
                    onValueChange = { v -> vm.update { it.copy(passwordBaru = v) } },
                    label = stringResource(R.string.kata_sandi_baru),
                    error = state.fieldErrors["password_baru"],
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                PasswordField(
                    value = state.konfirmasiPassword,
                    onValueChange = { v -> vm.update { it.copy(konfirmasiPassword = v) } },
                    label = stringResource(R.string.konfirmasi_kata_sandi_baru),
                    error = state.fieldErrors["konfirmasi_password"],
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
            PrimaryActionButton(
                text = stringResource(R.string.simpan_perubahan),
                loading = state.saving,
                onClick = { vm.save(onSaved) },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
        }
    }
}

@Composable
fun AkunListScreen(onBack: () -> Unit) {
    val vm = appViewModel { AkunViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val currentUserId = SessionManager.user.collectAsState().value?.id
    LaunchedEffect(Unit) { vm.load() }

    var roleTarget by remember { mutableStateOf<Pair<UserDto, String>?>(null) }
    var statusTarget by remember { mutableStateOf<Pair<UserDto, Int>?>(null) }
    var deactivateTarget by remember { mutableStateOf<UserDto?>(null) }

    roleTarget?.let { (target, newRole) ->
        ConfirmDialog(
            title = stringResource(R.string.ubah_peran_akun),
            text = stringResource(R.string.peran_akan_diubah_menjadi, target.nama, target.email, statusLabel(newRole)),
            confirmLabel = stringResource(R.string.ya_ubah),
            onConfirm = { vm.updateRole(target, newRole) },
            onDismiss = { roleTarget = null },
        )
    }
    statusTarget?.let { (target, aktif) ->
        ConfirmDialog(
            title = if (aktif == 1) stringResource(R.string.aktifkan_akun) else stringResource(R.string.nonaktifkan_akses_akun),
            text = if (aktif == 1) stringResource(R.string.akun_akan_dapat_masuk_kembali, target.nama)
            else stringResource(R.string.akun_tidak_dapat_masuk_sampai_diaktifkan_kembali, target.nama),
            confirmLabel = if (aktif == 1) stringResource(R.string.ya_aktifkan) else stringResource(R.string.ya_nonaktifkan),
            destructive = aktif != 1,
            onConfirm = { vm.setStatusAktif(target, aktif) },
            onDismiss = { statusTarget = null },
        )
    }
    deactivateTarget?.let { target ->
        ConfirmDialog(
            title = stringResource(R.string.nonaktifkan_akun_permanen),
            text = stringResource(R.string.akun_akan_dinonaktifkan_melalui_penghapusan_akun, target.nama),
            confirmLabel = stringResource(R.string.ya_nonaktifkan),
            destructive = true,
            onConfirm = { vm.nonaktifkan(target) },
            onDismiss = { deactivateTarget = null },
        )
    }

    ScreenScaffold(title = stringResource(R.string.kelola_akun), onBack = onBack) { padding ->
        ListStateContent(
            state = state.list,
            onRetry = { vm.load() },
            onLoadMore = { vm.load(reset = false) },
            emptyMessage = stringResource(R.string.tidak_ada_akun_yang_cocok_dengan_pencarian_atau),
            modifier = Modifier.padding(padding),
            itemKey = { it.id },
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp))) {
                    AppTextField(
                        value = state.q,
                        onValueChange = { vm.setQuery(it) },
                        label = stringResource(R.string.cari_nama_email_atau_nama_usaha),
                        imeAction = ImeAction.Search,
                        keyboardActions = KeyboardActions(onSearch = { vm.load() }),
                        trailing = {
                            IconButton(onClick = { vm.load() }) {
                                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cari))
                            }
                        },
                    )
                    StatusFilterChips(
                        options = listOf("" to stringResource(R.string.semua_peran), "ADMIN" to stringResource(R.string.admin), "TENANT" to stringResource(R.string.tenant)),
                        selected = state.role,
                        onSelect = { vm.setRole(it.orEmpty()) },
                    )
                    if (!state.list.loading && state.list.error == null && state.list.items.isNotEmpty()) {
                        Text(
                            "${state.list.total} akun ditemukan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
        ) { user ->
            AkunCard(
                user = user,
                isSelf = user.id == currentUserId,
                busy = state.busyId == user.id,
                onChangeRole = { roleTarget = user to if (user.role == "ADMIN") "TENANT" else "ADMIN" },
                onToggleStatus = { statusTarget = user to if (user.status_aktif == 1) 0 else 1 },
                onDeactivate = { deactivateTarget = user },
            )
        }
    }
}

@Composable
private fun AkunCard(
    user: UserDto,
    isSelf: Boolean,
    busy: Boolean,
    onChangeRole: () -> Unit,
    onToggleStatus: () -> Unit,
    onDeactivate: () -> Unit,
) {
    val aktif = user.status_aktif == 1
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(user.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_4dp))) {
                    StatusBadge(status = user.role)
                    StatusBadge(
                        status = if (aktif) "TERSEDIA" else "NONAKTIF",
                        label = if (aktif) stringResource(R.string.aktif) else stringResource(R.string.nonaktif),
                    )
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            if (!user.nama_usaha.isNullOrBlank()) {
                Text(stringResource(R.string.usaha_2, user.nama_usaha), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                stringResource(R.string.no_hp_terdaftar, user.no_hp ?: "-", formatTanggal(user.created_at)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isSelf) {
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                Text(
                    stringResource(R.string.ini_adalah_akun_anda_sendiri_peran_dan_status_ak),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onChangeRole,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (user.role == "ADMIN") stringResource(R.string.jadikan_tenant) else stringResource(R.string.jadikan_admin)) }
                    OutlinedButton(
                        onClick = onToggleStatus,
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (aktif) stringResource(R.string.nonaktifkan) else stringResource(R.string.aktifkan)) }
                }
                if (aktif) {
                    TextButton(
                        onClick = onDeactivate,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.hapus_nonaktifkan_akun), color = MaterialTheme.colorScheme.error) }
                }
            }
            if (busy) {
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                Text(stringResource(R.string.memproses_perubahan_akun), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun LaporanScreen(onBack: () -> Unit) {
    val vm = appViewModel { LaporanViewModel(it.repository) }
    val state by vm.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(title = stringResource(R.string.laporan_pendaftaran), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.ukuran_14dp)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
        ) {
            SectionCard(title = stringResource(R.string.periode_filter)) {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp))) {
                    DateField(
                        label = stringResource(R.string.dari_tanggal),
                        value = state.from,
                        onValueChange = { vm.setFrom(it) },
                        modifier = Modifier.weight(1f),
                    )
                    DateField(
                        label = stringResource(R.string.sampai_tanggal),
                        value = state.to,
                        onValueChange = { vm.setTo(it) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                Text(stringResource(R.string.status_pendaftaran), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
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
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { vm.load() },
                        enabled = !state.loading,
                        modifier = Modifier.weight(1f),
                    ) { Text(stringResource(R.string.tampilkan)) }
                    OutlinedButton(
                        onClick = { vm.unduhPdf(context) },
                        enabled = !state.downloading && !state.loading && state.error == null,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (state.downloading) stringResource(R.string.mengunduh) else stringResource(R.string.unduh_pdf)) }
                }
            }

            when {
                state.loading && state.data == null -> Box(
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_180dp)),
                    contentAlignment = Alignment.Center,
                ) { LoadingView() }
                state.error != null && state.data == null -> Box(
                    modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_180dp)),
                    contentAlignment = Alignment.Center,
                ) { ErrorView(message = state.error!!, onRetry = { vm.load() }) }
                else -> {
                    val data = state.data
                    if (state.loading) {
                        Text(stringResource(R.string.memuat_ulang_laporan), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (state.error != null) ErrorBanner(state.error)
                    if (data != null) {
                        SectionCard(title = stringResource(R.string.ringkasan)) {
                            InfoRow(stringResource(R.string.periode), "${formatTanggal(data.periode?.from)} s.d. ${formatTanggal(data.periode?.to)}")
                            InfoRow(stringResource(R.string.total_pendaftaran), data.ringkasan?.total?.toString() ?: "0")
                            val perStatus = data.ringkasan?.per_status.orEmpty()
                            InfoRow(stringResource(R.string.menunggu), (perStatus["MENUNGGU"] ?: 0).toString())
                            InfoRow(stringResource(R.string.diterima), (perStatus["DITERIMA"] ?: 0).toString())
                            InfoRow(stringResource(R.string.ditolak), (perStatus["DITOLAK"] ?: 0).toString())
                            InfoRow(stringResource(R.string.total_biaya_sewa), formatRupiah(data.ringkasan?.total_biaya_sewa ?: 0))
                        }
                        val items = data.items.orEmpty()
                        if (items.isEmpty()) {
                            EmptyView(message = stringResource(R.string.tidak_ada_pendaftaran_pada_periode_dan_filter_ya))
                        } else {
                            Text(
                                stringResource(R.string.rincian_pendaftaran, items.size),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(top = dimensionResource(R.dimen.ukuran_4dp)),
                            )
                            items.forEach { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
                                ) {
                                    Column(Modifier.padding(dimensionResource(R.dimen.ukuran_12dp))) {
                                        Row(verticalAlignment = Alignment.Top) {
                                            Column(Modifier.weight(1f)) {
                                                Text(item.nama_usaha, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    "${item.nama_tenant ?: "-"} · ${item.nama_event ?: "Event"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
                                            StatusBadge(status = item.status)
                                        }
                                        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                                        Text(
                                            stringResource(R.string.lapak_blok_2, item.kode_lapak ?: "-", item.blok ?: "-", formatRupiah(item.biaya_sewa)),
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                        Text(
                                            stringResource(R.string.diajukan_pembayaran, formatTanggal(item.created_at), statusLabel(item.status_pembayaran)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
        }
    }
}
