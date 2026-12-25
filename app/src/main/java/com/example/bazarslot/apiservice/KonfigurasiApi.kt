package com.example.bazarslot.apiservice

import com.example.bazarslot.BuildConfig
import com.example.bazarslot.penyimpanan.TokenStore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Authenticator
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val isPublic = path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/health")
        if (isPublic || request.header("Authorization") != null) {
            return chain.proceed(request)
        }
        val token = tokenStore.getAccessToken()
        val newRequest = if (!token.isNullOrBlank()) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}

/**
 * Mengarahkan setiap permintaan Retrofit ke endpoint aktif yang sedang sehat.
 * Path dan query dari Retrofit tetap dipertahankan; hanya skema/host/port yang
 * diganti sehingga aplikasi berpindah otomatis antara 10.0.2.2, 127.0.0.1
 * (adb reverse), dan localhost tanpa perlu membangun ulang Retrofit.
 */
class EndpointInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val tujuan = KonfigurasiApi.urlAktif
        val urlBaru = request.url.newBuilder()
            .scheme(tujuan.scheme)
            .host(tujuan.host)
            .port(tujuan.port)
            .build()
        val requestBaru = if (urlBaru == request.url) {
            request
        } else {
            request.newBuilder().url(urlBaru).build()
        }
        return chain.proceed(requestBaru)
    }
}

/**
 * REQ-6: ketika server membalas 401, aplikasi mengirim Refresh Token satu kali.
 * Bila sesi masih aktif token baru disimpan dan permintaan diulang; bila sudah
 * dicabut token lokal dihapus dan aplikasi diarahkan kembali ke Login.
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val gson: Gson,
) : Authenticator {

    private sealed interface RefreshResult {
        data class Success(val accessToken: String) : RefreshResult
        data object Revoked : RefreshResult
        data object NetworkError : RefreshResult
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh") ||
            path.endsWith("/auth/logout")
        ) {
            return null
        }
        if (response.priorResponse != null) {
            // Permintaan ulang tetap 401: jangan berulang tanpa batas.
            return null
        }

        synchronized(this) {
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()
            val currentToken = tokenStore.getAccessToken()
            // Permintaan lain mungkin sudah menyegarkan token lebih dulu.
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = tokenStore.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                expireSession()
                return null
            }

            return when (val result = refreshBlocking(refreshToken)) {
                is RefreshResult.Success -> {
                    tokenStore.saveAccessToken(result.accessToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${result.accessToken}")
                        .build()
                }
                is RefreshResult.Revoked -> {
                    expireSession()
                    null
                }
                is RefreshResult.NetworkError -> null
            }
        }
    }

    private fun expireSession() {
        tokenStore.clear()
        tokenStore.markSessionExpired()
    }

    private fun refreshBlocking(refreshToken: String): RefreshResult {
        return try {
            val refreshApi = Retrofit.Builder()
                .baseUrl(KonfigurasiApi.baseUrlAktif)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(ServiceApiBazarSlot::class.java)
            val response = runBlocking { refreshApi.refresh(mapOf("refresh_token" to refreshToken)) }
            val body = response.body()
            if (response.isSuccessful && body?.success == true && !body.data?.access_token.isNullOrBlank()) {
                RefreshResult.Success(body.data!!.access_token)
            } else if (response.code() == 401 || response.code() == 403) {
                RefreshResult.Revoked
            } else {
                RefreshResult.NetworkError
            }
        } catch (_: Exception) {
            RefreshResult.NetworkError
        }
    }
}

object KonfigurasiApi {
    val gson: Gson = GsonBuilder().setLenient().create()

    private fun normalisasi(url: String): String = if (url.endsWith("/")) url else "$url/"

    private val urlUtama: HttpUrl =
        normalisasi(BuildConfig.BASE_URL).toHttpUrlOrNull()
            ?: error("BASE_URL tidak valid: ${BuildConfig.BASE_URL}")

    /**
     * Kandidat alamat API sesuai prioritas:
     * 1) BuildConfig.BASE_URL (mis. 10.0.2.2 di emulator atau IP LAN di ponsel fisik),
     * 2) 127.0.0.1, 10.0.2.2, dan localhost pada port serta prefix path yang sama.
     *    Kandidat loopback dipakai otomatis saat `adb reverse tcp:1913 tcp:1913` aktif.
     */
    private val kandidatUrl: List<HttpUrl> = buildList {
        add(urlUtama)
        listOf("127.0.0.1", "10.0.2.2", "localhost").forEach { host ->
            val url = urlUtama.newBuilder().host(host).build()
            if (url !in this) add(url)
        }
    }

    @Volatile
    private var urlTerpilih: HttpUrl = urlUtama

    val urlAktif: HttpUrl get() = urlTerpilih
    val baseUrlAktif: String get() = urlTerpilih.toString()

    private val kunciProbe = Mutex()

    private val klienProbe: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(1_500, TimeUnit.MILLISECONDS)
        .readTimeout(2_000, TimeUnit.MILLISECONDS)
        .callTimeout(3_000, TimeUnit.MILLISECONDS)
        .retryOnConnectionFailure(false)
        .build()

    private fun cekKesehatan(url: HttpUrl): Boolean {
        return try {
            val permintaan = Request.Builder()
                .url(url.resolve("health")!!)
                .get()
                .build()
            klienProbe.newCall(permintaan).execute().use { respons -> respons.isSuccessful }
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Memeriksa semua kandidat endpoint secara paralel lalu memilih yang sehat.
     * Endpoint aktif dipertahankan bila masih sehat agar tidak berpindah tanpa perlu.
     * Dipanggil saat aplikasi dibuka, saat login, dan berkala di layar Login sehingga
     * aplikasi otomatis tersambung kembali begitu XAMPP/API dinyalakan.
     */
    suspend fun sinkronkanEndpoint(): Boolean = kunciProbe.withLock {
        val hasil = withContext(Dispatchers.IO) {
            coroutineScope {
                kandidatUrl.map { url ->
                    async { url to cekKesehatan(url) }
                }.awaitAll()
            }
        }
        val terpilih = hasil.firstOrNull { it.first == urlTerpilih && it.second }?.first
            ?: hasil.firstOrNull { it.second }?.first
        if (terpilih != null) {
            urlTerpilih = terpilih
            true
        } else {
            false
        }
    }

    fun buatOkHttp(tokenStore: TokenStore): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(EndpointInterceptor())
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, gson))
            .addInterceptor(logging)
            .build()
    }

    fun buatService(client: OkHttpClient): ServiceApiBazarSlot =
        Retrofit.Builder()
            .baseUrl(normalisasi(BuildConfig.BASE_URL))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ServiceApiBazarSlot::class.java)
}
