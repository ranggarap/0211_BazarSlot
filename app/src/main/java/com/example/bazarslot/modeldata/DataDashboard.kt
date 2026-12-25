package com.example.bazarslot.modeldata

/** Ringkasan jumlah beserta sebaran status. */
data class SummaryGroup(
    val total: Int = 0,
    val per_status: Map<String, Int>? = null,
)

/** Ringkasan pembayaran pada dashboard. */
data class PaymentSummary(
    val total: Int = 0,
    val per_status: Map<String, Int>? = null,
    val total_pendapatan: Int? = null,
    val total_dibayar: Int? = null,
)

/** Ringkasan pengguna pada dashboard Admin. */
data class UserSummary(
    val total: Int = 0,
    val tenant: Int = 0,
    val admin: Int = 0,
)

/** Ringkasan jumlah sederhana (produk, dokumen). */
data class CountGroup(
    val total: Int = 0,
)

/** Baris pendaftaran terbaru pada dashboard. */
data class PendaftaranTerbaru(
    val id_pendaftaran: Int = 0,
    val nama_usaha: String = "",
    val status: String = "",
    val created_at: String? = null,
    val nama_tenant: String? = null,
    val nama_event: String? = null,
    val kode_lapak: String? = null,
    val status_pembayaran: String? = null,
)

/** Respons GET /dashboard/summary (bentuk berbeda untuk Admin dan Tenant). */
data class SummaryDto(
    val role: String? = null,
    val events: SummaryGroup? = null,
    val lapak: SummaryGroup? = null,
    val pendaftaran: SummaryGroup? = null,
    val pembayaran: PaymentSummary? = null,
    val pengguna: UserSummary? = null,
    val produk: CountGroup? = null,
    val dokumen: CountGroup? = null,
    val pendaftaran_terbaru: List<PendaftaranTerbaru>? = null,
    val event_tersedia: Int? = null,
    val lapak_tersedia: Int? = null,
)
