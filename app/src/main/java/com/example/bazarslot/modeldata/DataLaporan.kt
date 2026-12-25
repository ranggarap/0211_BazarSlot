package com.example.bazarslot.modeldata

/** Periode laporan yang dipakai server. */
data class LaporanPeriode(
    val from: String? = null,
    val to: String? = null,
)

/** Ringkasan laporan pendaftaran. */
data class LaporanRingkasan(
    val total: Int = 0,
    val per_status: Map<String, Int>? = null,
    val total_biaya_sewa: Int = 0,
)

/** Satu baris laporan pendaftaran. */
data class LaporanItem(
    val id_pendaftaran: Int = 0,
    val nama_usaha: String = "",
    val jenis_usaha: String? = null,
    val status: String = "",
    val created_at: String? = null,
    val nama_tenant: String? = null,
    val email: String? = null,
    val no_hp: String? = null,
    val nama_event: String? = null,
    val tgl_mulai: String? = null,
    val tgl_selesai: String? = null,
    val kode_lapak: String? = null,
    val blok: String? = null,
    val biaya_sewa: Int = 0,
    val status_pembayaran: String? = null,
)

/** Respons GET /laporan/pendaftaran (format JSON). */
data class LaporanDto(
    val periode: LaporanPeriode? = null,
    val ringkasan: LaporanRingkasan? = null,
    val items: List<LaporanItem>? = null,
)
