package com.example.bazarslot.repositori

import android.app.Application
import android.content.Context
import com.example.bazarslot.apiservice.KonfigurasiApi
import com.example.bazarslot.apiservice.ServiceApiBazarSlot
import com.example.bazarslot.bantuan.SessionManager
import com.example.bazarslot.modeldata.UserDto
import com.example.bazarslot.penyimpanan.PdfHelper
import com.example.bazarslot.penyimpanan.TokenStore
import okhttp3.OkHttpClient

/**
 * Wadah dependensi aplikasi: penyimpanan sesi terenkripsi, repository jaringan,
 * dan pembuat dokumen PDF. Dipakai seluruh ViewModel melalui aplikasi.
 */
interface ContainerApp {
    val tokenStore: TokenStore
    val okHttpClient: OkHttpClient
    val repository: RepositoryBazarSlot
    val pdfHelper: PdfHelper
}

/** Implementasi bawaan: Retrofit + OkHttp dengan interceptor token dan auto-refresh 401. */
class DefaultContainerApp(context: Context) : ContainerApp {
    private val appContext = context.applicationContext

    override val tokenStore = TokenStore(appContext)
    override val okHttpClient: OkHttpClient = KonfigurasiApi.buatOkHttp(tokenStore)
    private val api: ServiceApiBazarSlot = KonfigurasiApi.buatService(okHttpClient)

    override val repository = RepositoryBazarSlot(api)
    override val pdfHelper = PdfHelper(appContext)
}

/** Application class aplikasi BazarSlot. */
class AplikasiBazarSlot : Application() {
    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
        val json = container.tokenStore.getUserJson()
        if (container.tokenStore.hasSession() && !json.isNullOrBlank()) {
            try {
                SessionManager.setUser(KonfigurasiApi.gson.fromJson(json, UserDto::class.java))
            } catch (_: Exception) {
                SessionManager.setUser(null)
            }
        }
    }
}
