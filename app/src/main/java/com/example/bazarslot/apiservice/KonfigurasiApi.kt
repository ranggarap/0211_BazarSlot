package com.example.bazarslot.apiservice

import com.example.bazarslot.BuildConfig
import com.example.bazarslot.penyimpanan.TokenStore
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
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
                .baseUrl(BuildConfig.BASE_URL)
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

    fun buatOkHttp(tokenStore: TokenStore): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, gson))
            .addInterceptor(logging)
            .build()
    }

    fun buatService(client: OkHttpClient): ServiceApiBazarSlot =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ServiceApiBazarSlot::class.java)
}
