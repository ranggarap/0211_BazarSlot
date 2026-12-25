package com.example.bazarslot.uicontroller

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bazarslot.bantuan.Messenger
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.repositori.AplikasiBazarSlot
import com.example.bazarslot.uicontroller.route.DestinasiAkun
import com.example.bazarslot.uicontroller.route.DestinasiBayar
import com.example.bazarslot.uicontroller.route.DestinasiBayarDetail
import com.example.bazarslot.uicontroller.route.DestinasiDokumen
import com.example.bazarslot.uicontroller.route.DestinasiDokumenDetail
import com.example.bazarslot.uicontroller.route.DestinasiEvent
import com.example.bazarslot.uicontroller.route.DestinasiEventDetail
import com.example.bazarslot.uicontroller.route.DestinasiEventForm
import com.example.bazarslot.uicontroller.route.DestinasiHome
import com.example.bazarslot.uicontroller.route.DestinasiLapakDetail
import com.example.bazarslot.uicontroller.route.DestinasiLapakForm
import com.example.bazarslot.uicontroller.route.DestinasiLapakGrid
import com.example.bazarslot.uicontroller.route.DestinasiLaporan
import com.example.bazarslot.uicontroller.route.DestinasiLogin
import com.example.bazarslot.uicontroller.route.DestinasiPendaftaran
import com.example.bazarslot.uicontroller.route.DestinasiPendaftaranDetail
import com.example.bazarslot.uicontroller.route.DestinasiPendaftaranForm
import com.example.bazarslot.uicontroller.route.DestinasiProduk
import com.example.bazarslot.uicontroller.route.DestinasiProdukDetail
import com.example.bazarslot.uicontroller.route.DestinasiProdukForm
import com.example.bazarslot.uicontroller.route.DestinasiProfil
import com.example.bazarslot.uicontroller.route.DestinasiProfilForm
import com.example.bazarslot.uicontroller.route.DestinasiQris
import com.example.bazarslot.uicontroller.route.DestinasiRegister
import com.example.bazarslot.uicontroller.route.DestinasiSplash
import com.example.bazarslot.view.AkunListScreen
import com.example.bazarslot.view.BayarDetailScreen
import com.example.bazarslot.view.BayarListScreen
import com.example.bazarslot.view.DokumenDetailScreen
import com.example.bazarslot.view.DokumenListScreen
import com.example.bazarslot.view.EventDetailScreen
import com.example.bazarslot.view.EventFormScreen
import com.example.bazarslot.view.EventListScreen
import com.example.bazarslot.view.HomeScreen
import com.example.bazarslot.view.LaporanScreen
import com.example.bazarslot.view.LapakDetailScreen
import com.example.bazarslot.view.LapakFormScreen
import com.example.bazarslot.view.LapakGridScreen
import com.example.bazarslot.view.LocalSnackbarHostState
import com.example.bazarslot.view.LoginScreen
import com.example.bazarslot.view.PendaftaranDetailScreen
import com.example.bazarslot.view.PendaftaranFormScreen
import com.example.bazarslot.view.PendaftaranListScreen
import com.example.bazarslot.view.ProdukDetailScreen
import com.example.bazarslot.view.ProdukFormScreen
import com.example.bazarslot.view.ProdukListScreen
import com.example.bazarslot.view.ProfilFormScreen
import com.example.bazarslot.view.ProfilScreen
import com.example.bazarslot.view.QrisScreen
import com.example.bazarslot.view.RegisterScreen
import com.example.bazarslot.view.SplashScreen
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.res.stringResource
import com.example.bazarslot.R

private data class TabItem(val route: String, val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    TabItem(DestinasiHome.route, R.string.beranda, Icons.Default.Home),
    TabItem(DestinasiEvent.route, R.string.event, Icons.Default.Event),
    TabItem(DestinasiPendaftaran.route, R.string.daftar, Icons.Default.Assignment),
    TabItem(DestinasiBayar.route, R.string.bayar_2, Icons.Default.Payments),
    TabItem(DestinasiProfil.route, R.string.profil, Icons.Default.Person),
)

private fun NavHostController.navigateClearingStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val app = context.applicationContext as AplikasiBazarSlot
    val user by SessionManager.user.collectAsState()
    val isAdmin = user?.role == "ADMIN"
    val isTenant = user?.role == "TENANT"

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Seluruh pesan hasil operasi dari ViewModel ditampilkan sebagai Snackbar lewat host global.
    LaunchedEffect(Unit) {
        Messenger.messages.collectLatest { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, withDismissAction = true)
        }
    }

    // Sesi kedaluwarsa: token sudah dihapus TokenAuthenticator; arahkan kembali ke Login.
    val pesanSesiBerakhir = stringResource(R.string.sesi_anda_telah_berakhir_silakan_masuk_kembali)
    LaunchedEffect(Unit) {
        app.container.tokenStore.sessionExpiredEvents.collect { expired ->
            if (expired) {
                app.container.tokenStore.consumeSessionExpired()
                SessionManager.setUser(null)
                if (currentRoute != DestinasiLogin.route && currentRoute != DestinasiSplash.route) {
                    Messenger.show(pesanSesiBerakhir)
                    navController.navigateClearingStack(DestinasiLogin.buatRoute())
                }
            }
        }
    }

    val showBottomBar = tabs.any { it.route == currentRoute }
    val bottomBar: @Composable () -> Unit = {
        if (showBottomBar) {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(DestinasiHome.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        }
    }

    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        NavHost(
            navController = navController,
            startDestination = DestinasiSplash.route,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(DestinasiSplash.route) {
                SplashScreen(
                    onResult = { loggedIn ->
                        navController.navigateClearingStack(
                            if (loggedIn) DestinasiHome.route else DestinasiLogin.buatRoute(),
                        )
                    },
                )
            }

            composable(
                route = DestinasiLogin.route,
                arguments = listOf(
                    navArgument(DestinasiLogin.emailArg) { type = NavType.StringType; defaultValue = "" },
                ),
            ) { entry ->
                val email = entry.arguments?.getString(DestinasiLogin.emailArg).orEmpty().let { Uri.decode(it) }
                LoginScreen(
                    initialEmail = email,
                    onLoginSuccess = { navController.navigateClearingStack(DestinasiHome.route) },
                    onGoRegister = { navController.navigate(DestinasiRegister.route) },
                )
            }

            composable(DestinasiRegister.route) {
                RegisterScreen(
                    onRegistered = { email ->
                        navController.navigate(DestinasiLogin.buatRoute(email)) {
                            popUpTo(DestinasiLogin.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(DestinasiHome.route) {
                HomeScreen(
                    bottomBar = bottomBar,
                    onOpenEvents = { navController.navigate(DestinasiEvent.route) },
                    onOpenPendaftaranList = { navController.navigate(DestinasiPendaftaran.route) },
                    onOpenPendaftaran = { navController.navigate(DestinasiPendaftaranDetail.buatRoute(it)) },
                    onOpenBayar = { navController.navigate(DestinasiBayar.route) },
                    onOpenProduk = { navController.navigate(DestinasiProduk.route) },
                    onOpenDokumen = { navController.navigate(DestinasiDokumen.route) },
                    onOpenQris = { navController.navigate(DestinasiQris.route) },
                    onOpenAkun = { navController.navigate(DestinasiAkun.route) },
                    onOpenLaporan = { navController.navigate(DestinasiLaporan.route) },
                )
            }

            composable(DestinasiEvent.route) {
                EventListScreen(
                    isAdmin = isAdmin,
                    bottomBar = bottomBar,
                    onOpenEvent = { navController.navigate(DestinasiEventDetail.buatRoute(it)) },
                    onOpenLapakGrid = { navController.navigate(DestinasiLapakGrid.buatRoute(it)) },
                    onAddEvent = { navController.navigate(DestinasiEventForm.buatRoute()) },
                    onEditEvent = { navController.navigate(DestinasiEventForm.buatRoute(it)) },
                )
            }

            composable(
                route = DestinasiEventDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiEventDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiEventDetail.idArg) ?: 0
                EventDetailScreen(
                    eventId = id,
                    isAdmin = isAdmin,
                    onBack = { navController.popBackStack() },
                    onOpenLapakGrid = { navController.navigate(DestinasiLapakGrid.buatRoute(it)) },
                    onEdit = { navController.navigate(DestinasiEventForm.buatRoute(it)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(
                route = DestinasiEventForm.route,
                arguments = listOf(
                    navArgument(DestinasiEventForm.idArg) { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiEventForm.idArg) ?: 0
                EventFormScreen(
                    editId = id,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(
                route = DestinasiLapakGrid.routeWithArgs,
                arguments = listOf(navArgument(DestinasiLapakGrid.eventIdArg) { type = NavType.IntType }),
            ) { entry ->
                val eventId = entry.arguments?.getInt(DestinasiLapakGrid.eventIdArg) ?: 0
                LapakGridScreen(
                    eventId = eventId,
                    isAdmin = isAdmin,
                    onBack = { navController.popBackStack() },
                    onOpenLapak = { navController.navigate(DestinasiLapakDetail.buatRoute(it)) },
                    onAddLapak = { navController.navigate(DestinasiLapakForm.buatRoute(eventId = it)) },
                )
            }

            composable(
                route = DestinasiLapakDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiLapakDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiLapakDetail.idArg) ?: 0
                LapakDetailScreen(
                    lapakId = id,
                    isAdmin = isAdmin,
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onRegister = { navController.navigate(DestinasiPendaftaranForm.buatRoute(lapakId = it)) },
                    onEdit = { navController.navigate(DestinasiLapakForm.buatRoute(id = it)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(
                route = DestinasiLapakForm.route,
                arguments = listOf(
                    navArgument(DestinasiLapakForm.eventIdArg) { type = NavType.IntType; defaultValue = 0 },
                    navArgument(DestinasiLapakForm.idArg) { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val eventId = entry.arguments?.getInt(DestinasiLapakForm.eventIdArg) ?: 0
                val id = entry.arguments?.getInt(DestinasiLapakForm.idArg) ?: 0
                LapakFormScreen(
                    eventId = eventId,
                    editId = id,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(DestinasiPendaftaran.route) {
                PendaftaranListScreen(
                    isAdmin = isAdmin,
                    bottomBar = bottomBar,
                    onOpenDetail = { navController.navigate(DestinasiPendaftaranDetail.buatRoute(it)) },
                )
            }

            composable(
                route = DestinasiPendaftaranDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiPendaftaranDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiPendaftaranDetail.idArg) ?: 0
                PendaftaranDetailScreen(
                    pendaftaranId = id,
                    isAdmin = isAdmin,
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onEdit = { pendaftaranId, lapakId ->
                        navController.navigate(
                            DestinasiPendaftaranForm.buatRoute(lapakId = lapakId, id = pendaftaranId),
                        )
                    },
                    onOpenPembayaran = { navController.navigate(DestinasiBayarDetail.buatRoute(it)) },
                    onAddProduk = { navController.navigate(DestinasiProdukForm.buatRoute(pendaftaranId = it)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(
                route = DestinasiPendaftaranForm.route,
                arguments = listOf(
                    navArgument(DestinasiPendaftaranForm.lapakIdArg) { type = NavType.IntType },
                    navArgument(DestinasiPendaftaranForm.idArg) { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val lapakId = entry.arguments?.getInt(DestinasiPendaftaranForm.lapakIdArg) ?: 0
                val id = entry.arguments?.getInt(DestinasiPendaftaranForm.idArg) ?: 0
                PendaftaranFormScreen(
                    lapakId = lapakId,
                    editId = id,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(DestinasiBayar.route) {
                BayarListScreen(
                    isAdmin = isAdmin,
                    bottomBar = bottomBar,
                    onOpenDetail = { navController.navigate(DestinasiBayarDetail.buatRoute(it)) },
                )
            }

            composable(
                route = DestinasiBayarDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiBayarDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiBayarDetail.idArg) ?: 0
                BayarDetailScreen(
                    pembayaranId = id,
                    isAdmin = isAdmin,
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onOpenDokumen = { navController.navigate(DestinasiDokumenDetail.buatRoute(it)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(DestinasiProduk.route) {
                ProdukListScreen(
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { navController.navigate(DestinasiProdukDetail.buatRoute(it)) },
                    onAddProduk = { navController.navigate(DestinasiProdukForm.buatRoute()) },
                )
            }

            composable(
                route = DestinasiProdukDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiProdukDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiProdukDetail.idArg) ?: 0
                ProdukDetailScreen(
                    produkId = id,
                    isAdmin = isAdmin,
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(DestinasiProdukForm.buatRoute(id = it)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(
                route = DestinasiProdukForm.route,
                arguments = listOf(
                    navArgument(DestinasiProdukForm.idArg) { type = NavType.IntType; defaultValue = 0 },
                    navArgument(DestinasiProdukForm.pendaftaranIdArg) { type = NavType.IntType; defaultValue = 0 },
                ),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiProdukForm.idArg) ?: 0
                val pendaftaranId = entry.arguments?.getInt(DestinasiProdukForm.pendaftaranIdArg) ?: 0
                ProdukFormScreen(
                    pendaftaranId = pendaftaranId,
                    editId = id,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(DestinasiDokumen.route) {
                DokumenListScreen(
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { navController.navigate(DestinasiDokumenDetail.buatRoute(it)) },
                )
            }

            composable(
                route = DestinasiDokumenDetail.routeWithArgs,
                arguments = listOf(navArgument(DestinasiDokumenDetail.idArg) { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments?.getInt(DestinasiDokumenDetail.idArg) ?: 0
                DokumenDetailScreen(
                    dokumenId = id,
                    isTenant = isTenant,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(DestinasiProfil.route) {
                ProfilScreen(
                    bottomBar = bottomBar,
                    isAdmin = isAdmin,
                    onOpenDokumen = { navController.navigate(DestinasiDokumen.route) },
                    onOpenProduk = { navController.navigate(DestinasiProduk.route) },
                    onOpenQris = { navController.navigate(DestinasiQris.route) },
                    onOpenAkun = { navController.navigate(DestinasiAkun.route) },
                    onOpenLaporan = { navController.navigate(DestinasiLaporan.route) },
                    onEditProfil = { navController.navigate(DestinasiProfilForm.route) },
                    onLoggedOut = { navController.navigateClearingStack(DestinasiLogin.buatRoute()) },
                )
            }

            composable(DestinasiProfilForm.route) {
                ProfilFormScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                )
            }

            composable(DestinasiQris.route) {
                QrisScreen(onBack = { navController.popBackStack() })
            }

            composable(DestinasiAkun.route) {
                AkunListScreen(onBack = { navController.popBackStack() })
            }

            composable(DestinasiLaporan.route) {
                LaporanScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
