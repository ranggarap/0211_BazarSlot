package com.example.bazarslot.repositori

import com.example.bazarslot.modeldata.ApiResponse
import com.example.bazarslot.modeldata.DokumenDto
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.modeldata.LapakDto
import com.example.bazarslot.modeldata.LaporanDto
import com.example.bazarslot.modeldata.LoginData
import com.example.bazarslot.modeldata.Meta
import com.example.bazarslot.modeldata.PembayaranDto
import com.example.bazarslot.modeldata.PendaftaranDto
import com.example.bazarslot.modeldata.PetaData
import com.example.bazarslot.modeldata.ProdukDto
import com.example.bazarslot.modeldata.QrisDto
import com.example.bazarslot.modeldata.QrisPembayaranDto
import com.example.bazarslot.modeldata.SummaryDto
import com.example.bazarslot.modeldata.UserDto
import com.example.bazarslot.apiservice.ServiceApiBazarSlot
import com.example.bazarslot.apiservice.KonfigurasiApi
import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.File

const val PESAN_KONEKSI_SERVER =
    "Tidak dapat terhubung ke server. Periksa koneksi dan pastikan API BazarSlot berjalan."

private const val JEDA_RETRY_CEPAT_MS = 150L
private const val JEDA_RETRY_LAMBAT_MS = 700L

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null, val meta: Meta? = null) : ApiResult<T>
    data class Error(
        val message: String,
        val errors: Map<String, String>? = null,
        val code: Int = 0,
    ) : ApiResult<Nothing>
}

class RepositoryBazarSlot(private val api: ServiceApiBazarSlot) {

    /* ------------------------------------------------------------ helpers */

    private fun parseError(raw: String?): ApiResponse<*>? {
        if (raw.isNullOrBlank()) return null
        return try {
            KonfigurasiApi.gson.fromJson(raw, ApiResponse::class.java)
        } catch (_: JsonParseException) {
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun networkError(): ApiResult.Error = ApiResult.Error(
        PESAN_KONEKSI_SERVER,
        null,
        0,
    )

    /**
     * Menjalankan permintaan dengan pemilihan ulang endpoint otomatis saat terjadi
     * gangguan jaringan. `retry` menentukan berapa kali permintaan diulang setelah
     * endpoint sehat ditemukan (dipakai untuk login, registrasi, dan pemeriksaan sesi).
     */
    private suspend fun <T> call(
        retry: Int = 0,
        block: suspend () -> Response<ApiResponse<T>>,
    ): ApiResult<T> {
        var percobaan = 0
        while (true) {
            try {
                val response = block()
                val body = response.body()
                return if (response.isSuccessful && body != null && body.success) {
                    @Suppress("UNCHECKED_CAST")
                    val data = (body.data ?: Unit) as T
                    ApiResult.Success(data, body.message, body.meta)
                } else {
                    val parsed = parseError(response.errorBody()?.string())
                    ApiResult.Error(
                        parsed?.message ?: body?.message ?: "Permintaan gagal (kode ${response.code()}).",
                        parsed?.errors ?: body?.errors,
                        response.code(),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                val tersambung = KonfigurasiApi.sinkronkanEndpoint()
                if (percobaan >= retry) return networkError()
                percobaan++
                delay(if (tersambung) JEDA_RETRY_CEPAT_MS else JEDA_RETRY_LAMBAT_MS)
            }
        }
    }

    private suspend fun callUnit(block: suspend () -> Response<*>): ApiResult<Unit> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                ApiResult.Success(Unit, "Berhasil.")
            } else {
                val parsed = parseError(response.errorBody()?.string())
                ApiResult.Error(
                    parsed?.message ?: "Permintaan gagal (kode ${response.code()}).",
                    parsed?.errors,
                    response.code(),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            KonfigurasiApi.sinkronkanEndpoint()
            networkError()
        }
    }

    private suspend fun rawCall(block: suspend () -> Response<ResponseBody>): ApiResult<ByteArray> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                ApiResult.Success(response.body()?.bytes() ?: ByteArray(0), "Berhasil.")
            } else {
                val parsed = parseError(response.errorBody()?.string())
                ApiResult.Error(
                    parsed?.message ?: "Berkas gagal diunduh (kode ${response.code()}).",
                    parsed?.errors,
                    response.code(),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            KonfigurasiApi.sinkronkanEndpoint()
            networkError()
        }
    }

    private fun text(value: String): RequestBody =
        value.toRequestBody("text/plain; charset=utf-8".toMediaTypeOrNull())

    private fun fields(map: Map<String, String>): Map<String, RequestBody> =
        map.mapValues { text(it.value) }

    private fun filePart(field: String, file: File, mime: String?): MultipartBody.Part {
        val type = (mime ?: guessMime(file.name)).toMediaTypeOrNull()
        return MultipartBody.Part.createFormData(field, file.name, file.asRequestBody(type))
    }

    private fun guessMime(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "pdf" -> "application/pdf"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        else -> "application/octet-stream"
    }

    /* ------------------------------------------------------------ auth */

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        noHp: String,
        namaUsaha: String,
    ): ApiResult<UserDto> = call(retry = 1) {
        api.register(
            mapOf(
                "nama" to nama,
                "email" to email,
                "password" to password,
                "no_hp" to noHp,
                "nama_usaha" to namaUsaha,
            ),
        )
    }

    suspend fun login(email: String, password: String): ApiResult<LoginData> =
        call(retry = 2) { api.login(mapOf("email" to email, "password" to password)) }

    suspend fun logout(): ApiResult<Unit> = callUnit { api.logout() }

    suspend fun me(): ApiResult<UserDto> = call(retry = 2) { api.me() }

    suspend fun updateMe(body: Map<String, Any?>): ApiResult<UserDto> = call { api.updateMe(body) }

    /* ------------------------------------------------------------ events */

    suspend fun events(
        q: String? = null,
        status: String? = null,
        tanggal: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<EventDto>> = call { api.events(q, status, tanggal, page, limit) }

    suspend fun event(id: Int): ApiResult<EventDto> = call { api.event(id) }

    suspend fun eventLapak(id: Int): ApiResult<List<LapakDto>> = call { api.eventLapak(id) }

    suspend fun createEvent(fields: Map<String, String>, banner: File?, bannerMime: String?): ApiResult<EventDto> =
        call {
            api.createEvent(
                fields(fields),
                banner?.let { filePart("banner", it, bannerMime) },
            )
        }

    suspend fun updateEvent(id: Int, fields: Map<String, String>, banner: File?, bannerMime: String?): ApiResult<EventDto> =
        call {
            val all = fields.toMutableMap() + ("_method" to "PUT")
            api.updateEvent(
                id,
                fields(all),
                banner?.let { filePart("banner", it, bannerMime) },
            )
        }

    suspend fun updateEventStatus(id: Int, status: String): ApiResult<EventDto> =
        call { api.updateEventStatus(id, mapOf("status" to status)) }

    suspend fun deleteEvent(id: Int): ApiResult<Unit> = callUnit { api.deleteEvent(id) }

    /* ------------------------------------------------------------ lapak */

    suspend fun lapak(
        eventId: Int? = null,
        status: String? = null,
        blok: String? = null,
        q: String? = null,
        minBiaya: Int? = null,
        maxBiaya: Int? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<LapakDto>> = call {
        api.lapak(eventId, status, blok, q, minBiaya, maxBiaya, page, limit)
    }

    suspend fun petaLapak(eventId: Int? = null): ApiResult<PetaData> = call { api.petaLapak(eventId) }

    suspend fun lapakDetail(id: Int): ApiResult<LapakDto> = call { api.lapakDetail(id) }

    suspend fun createLapak(fields: Map<String, String>, gambar: File?, mime: String?): ApiResult<LapakDto> =
        call {
            api.createLapak(fields(fields), gambar?.let { filePart("gambar", it, mime) })
        }

    suspend fun updateLapak(id: Int, fields: Map<String, String>, gambar: File?, mime: String?): ApiResult<LapakDto> =
        call {
            val all = fields.toMutableMap() + ("_method" to "PUT")
            api.updateLapak(id, fields(all), gambar?.let { filePart("gambar", it, mime) })
        }

    suspend fun updateLapakStatus(id: Int, status: String): ApiResult<LapakDto> =
        call { api.updateLapakStatus(id, mapOf("status" to status)) }

    suspend fun deleteLapak(id: Int): ApiResult<Unit> = callUnit { api.deleteLapak(id) }

    /* ------------------------------------------------------------ pendaftaran */

    suspend fun pendaftaran(
        q: String? = null,
        eventId: Int? = null,
        status: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<PendaftaranDto>> = call { api.pendaftaran(q, eventId, status, page, limit) }

    suspend fun pendaftaranDetail(id: Int): ApiResult<PendaftaranDto> = call { api.pendaftaranDetail(id) }

    suspend fun pendaftaranDokumen(id: Int): ApiResult<ByteArray> = rawCall { api.pendaftaranDokumen(id) }

    suspend fun createPendaftaran(fields: Map<String, String>, dokumen: File?, mime: String?): ApiResult<PendaftaranDto> =
        call {
            api.createPendaftaran(fields(fields), dokumen?.let { filePart("dokumen", it, mime) })
        }

    suspend fun updatePendaftaran(id: Int, fields: Map<String, String>, dokumen: File?, mime: String?): ApiResult<PendaftaranDto> =
        call {
            val all = fields.toMutableMap() + ("_method" to "PUT")
            api.updatePendaftaran(id, fields(all), dokumen?.let { filePart("dokumen", it, mime) })
        }

    suspend fun verifikasiPendaftaran(id: Int, status: String, catatan: String?): ApiResult<PendaftaranDto> =
        call {
            val body = mutableMapOf<String, Any?>("status" to status)
            if (catatan != null) body["catatan_admin"] = catatan
            api.verifikasiPendaftaran(id, body)
        }

    suspend fun deletePendaftaran(id: Int): ApiResult<Unit> = callUnit { api.deletePendaftaran(id) }

    /* ------------------------------------------------------------ pembayaran */

    suspend fun pembayaran(
        q: String? = null,
        pendaftaranId: Int? = null,
        status: String? = null,
        tanggal: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<PembayaranDto>> = call {
        api.pembayaran(q, pendaftaranId, status, tanggal, page, limit)
    }

    suspend fun pembayaranDetail(id: Int): ApiResult<PembayaranDto> = call { api.pembayaranDetail(id) }

    suspend fun pembayaranQris(id: Int): ApiResult<QrisPembayaranDto> = call { api.pembayaranQris(id) }

    suspend fun pembayaranBukti(id: Int): ApiResult<ByteArray> = rawCall { api.pembayaranBukti(id) }

    suspend fun createPembayaran(idPendaftaran: Int, jumlah: Int? = null): ApiResult<PembayaranDto> =
        call {
            val body = mutableMapOf<String, Any?>("id_pendaftaran" to idPendaftaran)
            if (jumlah != null) body["jumlah"] = jumlah
            api.createPembayaran(body)
        }

    suspend fun uploadBukti(id: Int, bukti: File, mime: String?): ApiResult<PembayaranDto> =
        call { api.uploadBukti(id, filePart("bukti", bukti, mime)) }

    suspend fun verifikasiPembayaran(id: Int, status: String): ApiResult<PembayaranDto> =
        call { api.verifikasiPembayaran(id, mapOf("status" to status)) }

    suspend fun deletePembayaran(id: Int): ApiResult<Unit> = callUnit { api.deletePembayaran(id) }

    /* ------------------------------------------------------------ qris */

    suspend fun qris(): ApiResult<QrisDto> = call { api.qris() }

    suspend fun uploadQris(kodeQris: String, gambar: File, mime: String?): ApiResult<QrisDto> =
        call {
            api.uploadQris(mapOf("kode_qris" to text(kodeQris)), filePart("gambar", gambar, mime))
        }

    /* ------------------------------------------------------------ produk */

    suspend fun produk(
        q: String? = null,
        pendaftaranId: Int? = null,
        kategori: String? = null,
        minHarga: Int? = null,
        maxHarga: Int? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<ProdukDto>> = call {
        api.produk(q, pendaftaranId, kategori, minHarga, maxHarga, page, limit)
    }

    suspend fun produkDetail(id: Int): ApiResult<ProdukDto> = call { api.produkDetail(id) }

    suspend fun createProduk(fields: Map<String, String>, gambar: File?, mime: String?): ApiResult<ProdukDto> =
        call {
            api.createProduk(fields(fields), gambar?.let { filePart("gambar", it, mime) })
        }

    suspend fun updateProduk(id: Int, fields: Map<String, String>, gambar: File?, mime: String?): ApiResult<ProdukDto> =
        call {
            val all = fields.toMutableMap() + ("_method" to "PUT")
            api.updateProduk(id, fields(all), gambar?.let { filePart("gambar", it, mime) })
        }

    suspend fun deleteProduk(id: Int): ApiResult<Unit> = callUnit { api.deleteProduk(id) }

    /* ------------------------------------------------------------ dokumen */

    suspend fun dokumen(
        q: String? = null,
        jenis: String? = null,
        tanggal: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<List<DokumenDto>> = call { api.dokumen(q, jenis, tanggal, page, limit) }

    suspend fun dokumenDetail(id: Int): ApiResult<DokumenDto> = call { api.dokumenDetail(id) }

    suspend fun generateDokumen(idPembayaran: Int): ApiResult<DokumenDto> =
        call { api.generateDokumen(mapOf("id_pembayaran" to idPembayaran)) }

    suspend fun uploadDokumenBerkas(id: Int, pdf: File): ApiResult<DokumenDto> =
        call { api.uploadDokumenBerkas(id, filePart("pdf", pdf, "application/pdf")) }

    suspend fun reissueDokumen(id: Int): ApiResult<DokumenDto> = call { api.reissueDokumen(id) }

    suspend fun dokumenPdf(id: Int): ApiResult<ByteArray> = rawCall { api.dokumenPdf(id) }

    suspend fun deleteDokumen(id: Int): ApiResult<Unit> = callUnit { api.deleteDokumen(id) }

    /* ------------------------------------------------------------ dashboard, laporan, users */

    suspend fun dashboardSummary(): ApiResult<SummaryDto> = call { api.dashboardSummary() }

    suspend fun laporan(from: String?, to: String?, status: String? = null): ApiResult<LaporanDto> =
        call { api.laporan(from, to, status) }

    suspend fun laporanPdf(from: String?, to: String?, status: String? = null): ApiResult<ByteArray> =
        rawCall { api.laporanPdf(from, to, status, null, "pdf") }

    suspend fun users(q: String? = null, role: String? = null, page: Int = 1, limit: Int = 20): ApiResult<List<UserDto>> =
        call { api.users(q, role, page, limit) }

    suspend fun updateUser(id: Int, body: Map<String, Any?>): ApiResult<UserDto> = call { api.updateUser(id, body) }

    suspend fun deactivateUser(id: Int): ApiResult<Unit> = callUnit { api.deactivateUser(id) }
}
