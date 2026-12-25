package com.example.bazarslot.apiservice

import com.example.bazarslot.modeldata.ApiResponse
import com.example.bazarslot.modeldata.DokumenDto
import com.example.bazarslot.modeldata.EventDto
import com.example.bazarslot.modeldata.LapakDto
import com.example.bazarslot.modeldata.LaporanDto
import com.example.bazarslot.modeldata.LoginData
import com.example.bazarslot.modeldata.PembayaranDto
import com.example.bazarslot.modeldata.PendaftaranDto
import com.example.bazarslot.modeldata.PetaData
import com.example.bazarslot.modeldata.ProdukDto
import com.example.bazarslot.modeldata.QrisDto
import com.example.bazarslot.modeldata.QrisPembayaranDto
import com.example.bazarslot.modeldata.RefreshData
import com.example.bazarslot.modeldata.SummaryDto
import com.example.bazarslot.modeldata.UserDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiBazarSlot {

    @GET("health")
    suspend fun health(): Response<ApiResponse<Map<String, Any?>>>

    // ---------------- Auth ----------------
    @POST("auth/register")
    suspend fun register(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Map<String, Any?>>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserDto>>

    @PUT("auth/me")
    suspend fun updateMe(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<UserDto>>

    // ---------------- Events ----------------
    @GET("events")
    suspend fun events(
        @Query("q") q: String? = null,
        @Query("status") status: String? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<EventDto>>>

    @GET("events/{id}")
    suspend fun event(@Path("id") id: Int): Response<ApiResponse<EventDto>>

    @GET("events/{id}/lapak")
    suspend fun eventLapak(@Path("id") id: Int): Response<ApiResponse<List<LapakDto>>>

    @Multipart
    @POST("events")
    suspend fun createEvent(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part banner: MultipartBody.Part? = null,
    ): Response<ApiResponse<EventDto>>

    @Multipart
    @POST("events/{id}")
    suspend fun updateEvent(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part banner: MultipartBody.Part? = null,
    ): Response<ApiResponse<EventDto>>

    @PATCH("events/{id}/status")
    suspend fun updateEventStatus(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<ApiResponse<EventDto>>

    @DELETE("events/{id}")
    suspend fun deleteEvent(@Path("id") id: Int): Response<Unit>

    // ---------------- Lapak ----------------
    @GET("lapak")
    suspend fun lapak(
        @Query("event_id") eventId: Int? = null,
        @Query("status") status: String? = null,
        @Query("blok") blok: String? = null,
        @Query("q") q: String? = null,
        @Query("min_biaya") minBiaya: Int? = null,
        @Query("max_biaya") maxBiaya: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<LapakDto>>>

    @GET("lapak/peta")
    suspend fun petaLapak(@Query("event_id") eventId: Int? = null): Response<ApiResponse<PetaData>>

    @GET("lapak/{id}")
    suspend fun lapakDetail(@Path("id") id: Int): Response<ApiResponse<LapakDto>>

    @Multipart
    @POST("lapak")
    suspend fun createLapak(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part gambar: MultipartBody.Part? = null,
    ): Response<ApiResponse<LapakDto>>

    @Multipart
    @POST("lapak/{id}")
    suspend fun updateLapak(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part gambar: MultipartBody.Part? = null,
    ): Response<ApiResponse<LapakDto>>

    @PATCH("lapak/{id}/status")
    suspend fun updateLapakStatus(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<ApiResponse<LapakDto>>

    @DELETE("lapak/{id}")
    suspend fun deleteLapak(@Path("id") id: Int): Response<Unit>

    // ---------------- Pendaftaran ----------------
    @GET("pendaftaran")
    suspend fun pendaftaran(
        @Query("q") q: String? = null,
        @Query("event_id") eventId: Int? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<PendaftaranDto>>>

    @GET("pendaftaran/{id}")
    suspend fun pendaftaranDetail(@Path("id") id: Int): Response<ApiResponse<PendaftaranDto>>

    @GET("pendaftaran/{id}/dokumen")
    suspend fun pendaftaranDokumen(@Path("id") id: Int): Response<ResponseBody>

    @Multipart
    @POST("pendaftaran")
    suspend fun createPendaftaran(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part dokumen: MultipartBody.Part? = null,
    ): Response<ApiResponse<PendaftaranDto>>

    @Multipart
    @POST("pendaftaran/{id}")
    suspend fun updatePendaftaran(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part dokumen: MultipartBody.Part? = null,
    ): Response<ApiResponse<PendaftaranDto>>

    @PATCH("pendaftaran/{id}/verifikasi")
    suspend fun verifikasiPendaftaran(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<ApiResponse<PendaftaranDto>>

    @DELETE("pendaftaran/{id}")
    suspend fun deletePendaftaran(@Path("id") id: Int): Response<Unit>

    // ---------------- Pembayaran ----------------
    @GET("pembayaran")
    suspend fun pembayaran(
        @Query("q") q: String? = null,
        @Query("pendaftaran_id") pendaftaranId: Int? = null,
        @Query("status") status: String? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<PembayaranDto>>>

    @GET("pembayaran/{id}")
    suspend fun pembayaranDetail(@Path("id") id: Int): Response<ApiResponse<PembayaranDto>>

    @GET("pembayaran/{id}/qris")
    suspend fun pembayaranQris(@Path("id") id: Int): Response<ApiResponse<QrisPembayaranDto>>

    @GET("pembayaran/{id}/bukti")
    suspend fun pembayaranBukti(@Path("id") id: Int): Response<ResponseBody>

    @POST("pembayaran")
    suspend fun createPembayaran(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<PembayaranDto>>

    @Multipart
    @POST("pembayaran/{id}/bukti")
    suspend fun uploadBukti(
        @Path("id") id: Int,
        @Part bukti: MultipartBody.Part,
    ): Response<ApiResponse<PembayaranDto>>

    @PATCH("pembayaran/{id}/verifikasi")
    suspend fun verifikasiPembayaran(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<ApiResponse<PembayaranDto>>

    @DELETE("pembayaran/{id}")
    suspend fun deletePembayaran(@Path("id") id: Int): Response<Unit>

    // ---------------- QRIS ----------------
    @GET("qris")
    suspend fun qris(): Response<ApiResponse<QrisDto>>

    @Multipart
    @POST("qris")
    suspend fun uploadQris(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part gambar: MultipartBody.Part,
    ): Response<ApiResponse<QrisDto>>

    // ---------------- Produk ----------------
    @GET("produk")
    suspend fun produk(
        @Query("q") q: String? = null,
        @Query("pendaftaran_id") pendaftaranId: Int? = null,
        @Query("kategori") kategori: String? = null,
        @Query("min_harga") minHarga: Int? = null,
        @Query("max_harga") maxHarga: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<ProdukDto>>>

    @GET("produk/{id}")
    suspend fun produkDetail(@Path("id") id: Int): Response<ApiResponse<ProdukDto>>

    @Multipart
    @POST("produk")
    suspend fun createProduk(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part gambar: MultipartBody.Part? = null,
    ): Response<ApiResponse<ProdukDto>>

    @Multipart
    @POST("produk/{id}")
    suspend fun updateProduk(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part gambar: MultipartBody.Part? = null,
    ): Response<ApiResponse<ProdukDto>>

    @DELETE("produk/{id}")
    suspend fun deleteProduk(@Path("id") id: Int): Response<Unit>

    // ---------------- Dokumen ----------------
    @GET("dokumen")
    suspend fun dokumen(
        @Query("q") q: String? = null,
        @Query("jenis") jenis: String? = null,
        @Query("tanggal") tanggal: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<DokumenDto>>>

    @GET("dokumen/{id}")
    suspend fun dokumenDetail(@Path("id") id: Int): Response<ApiResponse<DokumenDto>>

    @POST("dokumen/generate")
    suspend fun generateDokumen(@Body body: Map<String, @JvmSuppressWildcards Any?>): Response<ApiResponse<DokumenDto>>

    @Multipart
    @POST("dokumen/{id}/berkas")
    suspend fun uploadDokumenBerkas(
        @Path("id") id: Int,
        @Part pdf: MultipartBody.Part,
    ): Response<ApiResponse<DokumenDto>>

    @PUT("dokumen/{id}")
    suspend fun reissueDokumen(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?> = emptyMap(),
    ): Response<ApiResponse<DokumenDto>>

    @GET("dokumen/{id}/pdf")
    suspend fun dokumenPdf(@Path("id") id: Int): Response<ResponseBody>

    @DELETE("dokumen/{id}")
    suspend fun deleteDokumen(@Path("id") id: Int): Response<Unit>

    // ---------------- Dashboard, Laporan, Users ----------------
    @GET("dashboard/summary")
    suspend fun dashboardSummary(): Response<ApiResponse<SummaryDto>>

    @GET("laporan/pendaftaran")
    suspend fun laporan(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("status") status: String? = null,
        @Query("event_id") eventId: Int? = null,
    ): Response<ApiResponse<LaporanDto>>

    @GET("laporan/pendaftaran")
    suspend fun laporanPdf(
        @Query("from") from: String? = null,
        @Query("to") to: String? = null,
        @Query("status") status: String? = null,
        @Query("event_id") eventId: Int? = null,
        @Query("format") format: String = "pdf",
    ): Response<ResponseBody>

    @GET("users")
    suspend fun users(
        @Query("q") q: String? = null,
        @Query("role") role: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiResponse<List<UserDto>>>

    @PATCH("users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body body: Map<String, @JvmSuppressWildcards Any?>,
    ): Response<ApiResponse<UserDto>>

    @DELETE("users/{id}")
    suspend fun deactivateUser(@Path("id") id: Int): Response<Unit>
}
