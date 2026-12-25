package com.example.bazarslot.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bazarslot.view.AppLogo
import com.example.bazarslot.view.AppTextField
import com.example.bazarslot.view.ErrorBanner
import com.example.bazarslot.view.PasswordField
import com.example.bazarslot.view.PrimaryActionButton
import com.example.bazarslot.view.ScreenScaffold
import com.example.bazarslot.ui.theme.AmberContainer
import com.example.bazarslot.ui.theme.AmberOnContainer
import com.example.bazarslot.ui.theme.GrayContainer
import com.example.bazarslot.ui.theme.GrayOnContainer
import com.example.bazarslot.ui.theme.GreenContainer
import com.example.bazarslot.ui.theme.GreenOnContainer
import com.example.bazarslot.viewmodel.appViewModel
import com.example.bazarslot.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun SplashScreen(onResult: (Boolean) -> Unit) {
    val vm = appViewModel { AuthViewModel(it.repository, it.tokenStore) }
    LaunchedEffect(Unit) {
        delay(900)
        vm.checkSession { allowed -> onResult(allowed) }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_96dp)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_28dp)),
                color = Color.White,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.bs),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_18dp)))
            Text(stringResource(R.string.bazarslot), color = Color.White, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
            Text(
                stringResource(R.string.kelola_bazar_lapak_dan_pembayaran_dalam_satu_apl),
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.ukuran_32dp)),
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_28dp)))
            CircularProgressIndicator(color = Color.White, strokeWidth = dimensionResource(R.dimen.ukuran_3dp), modifier = Modifier.size(dimensionResource(R.dimen.ukuran_30dp)))
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            Text(stringResource(R.string.memeriksa_sesi), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LoginScreen(
    initialEmail: String,
    onLoginSuccess: () -> Unit,
    onGoRegister: () -> Unit,
) {
    val vm = appViewModel { AuthViewModel(it.repository, it.tokenStore) }
    val state by vm.state.collectAsState()
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.pantauKoneksi() }

    Box(modifier = Modifier.fillMaxSize()) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.ukuran_24dp), vertical = dimensionResource(R.dimen.ukuran_24dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_12dp)))
            AppLogo()
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_14dp)))
            Text(stringResource(R.string.masuk_ke_bazarslot), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
            Text(
                stringResource(R.string.gunakan_akun_admin_atau_tenant_anda),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_12dp)))
            StatusKoneksiServer(state.serverTerhubung)
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_16dp)))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_2dp)),
            ) {
                Column(Modifier.padding(dimensionResource(R.dimen.ukuran_16dp))) {
                    ErrorBanner(state.error)
                    if (state.error != null) Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    AppTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            vm.clearError()
                        },
                        label = stringResource(R.string.email),
                        error = state.fieldErrors["email"],
                        keyboardType = KeyboardType.Email,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    PasswordField(
                        value = password,
                        onValueChange = {
                            password = it
                            vm.clearError()
                        },
                        label = stringResource(R.string.kata_sandi),
                        error = state.fieldErrors["password"],
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_18dp)))
                    PrimaryActionButton(
                        text = stringResource(R.string.masuk),
                        loading = state.loading,
                        onClick = { vm.login(email, password, onLoginSuccess) },
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(R.string.belum_punya_akun), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onGoRegister) { Text(stringResource(R.string.daftar)) }
                    }
                }
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_18dp)))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
            ) {
                Column(Modifier.padding(dimensionResource(R.dimen.ukuran_14dp))) {
                    Text(
                        stringResource(R.string.akun_demo),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
                    Text(
                        stringResource(R.string.ketuk_salah_satu_akun_untuk_mengisi_formulir_sec),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
                    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                email = "admin@bazarslot.id"
                                password = "Admin#12345"
                                vm.clearError()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.admin))
                        }
                        OutlinedButton(
                            onClick = {
                                email = "tenant@bazarslot.id"
                                password = "Tenant#12345"
                                vm.clearError()
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_16dp)))
                            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_4dp)))
                            Text(stringResource(R.string.tenant))
                        }
                    }
                }
            }
        }
    }
    androidx.compose.material3.SnackbarHost(
        hostState = com.example.bazarslot.view.LocalSnackbarHostState.current,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(dimensionResource(R.dimen.ukuran_12dp)),
    )
    }
}

@Composable
private fun StatusKoneksiServer(terhubung: Boolean?) {
    val latar: Color
    val warnaTeks: Color
    val label: String
    when (terhubung) {
        true -> {
            latar = GreenContainer
            warnaTeks = GreenOnContainer
            label = stringResource(R.string.server_terhubung)
        }
        false -> {
            latar = AmberContainer
            warnaTeks = AmberOnContainer
            label = stringResource(R.string.server_belum_aktif)
        }
        null -> {
            latar = GrayContainer
            warnaTeks = GrayOnContainer
            label = stringResource(R.string.menghubungkan_ke_server)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)),
        color = latar,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.ukuran_12dp),
                vertical = dimensionResource(R.dimen.ukuran_8dp),
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_8dp))
                    .background(warnaTeks, CircleShape),
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = warnaTeks,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun RegisterScreen(
    onRegistered: (String) -> Unit,
    onBack: () -> Unit,
) {
    val vm = appViewModel { AuthViewModel(it.repository, it.tokenStore) }
    val state by vm.state.collectAsState()
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var namaUsaha by remember { mutableStateOf("") }

    ScreenScaffold(title = stringResource(R.string.daftar_tenant), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.ukuran_16dp)),
        ) {
            Text(
                stringResource(R.string.buat_akun_tenant_untuk_mendaftarkan_usaha_anda_p),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_14dp)))
            ErrorBanner(state.error)
            if (state.error != null) Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            AppTextField(
                value = nama,
                onValueChange = { nama = it; vm.clearError() },
                label = stringResource(R.string.nama_lengkap),
                error = state.fieldErrors["nama"],
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            AppTextField(
                value = email,
                onValueChange = { email = it; vm.clearError() },
                label = stringResource(R.string.email),
                error = state.fieldErrors["email"],
                keyboardType = KeyboardType.Email,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            PasswordField(
                value = password,
                onValueChange = { password = it; vm.clearError() },
                label = stringResource(R.string.kata_sandi),
                error = state.fieldErrors["password"],
            )
            Text(
                stringResource(R.string.minimal_8_karakter),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = dimensionResource(R.dimen.ukuran_4dp), top = dimensionResource(R.dimen.ukuran_2dp)),
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            AppTextField(
                value = noHp,
                onValueChange = { noHp = it; vm.clearError() },
                label = stringResource(R.string.nomor_telepon),
                error = state.fieldErrors["no_hp"],
                keyboardType = KeyboardType.Phone,
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
            AppTextField(
                value = namaUsaha,
                onValueChange = { namaUsaha = it; vm.clearError() },
                label = stringResource(R.string.nama_usaha),
                error = state.fieldErrors["nama_usaha"],
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_18dp)))
            PrimaryActionButton(
                text = stringResource(R.string.daftar),
                loading = state.loading,
                onClick = {
                    vm.register(nama, email, password, noHp, namaUsaha, onRegistered)
                },
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.sudah_punya_akun), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onBack) { Text(stringResource(R.string.masuk)) }
            }
        }
    }
}
