package com.example.bazarslot.modeldata

/** Data event bazar. */
data class EventDto(
    val id_event: Int = 0,
    val nama_event: String = "",
    val deskripsi: String? = null,
    val tgl_mulai: String = "",
    val tgl_selesai: String = "",
    val lokasi: String = "",
    val kuota: Int = 0,
    val biaya_sewa: Int = 0,
    val status: String = "DRAFT",
    val banner: String? = null,
    val banner_url: String? = null,
    val jumlah_lapak: Int? = null,
    val jumlah_lapak_tersedia: Int? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
)
