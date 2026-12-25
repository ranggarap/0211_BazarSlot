package com.example.bazarslot.modeldata

/** Data dokumen PDF gabungan "BUKTI PEMBAYARAN & SURAT IZIN BERJUALAN". */
data class DokumenDto(
    val id_dokumen: Int = 0,
    val id_pembayaran: Int = 0,
    val jenis: String = "ASLI",
    val nomor_dokumen: String = "",
    val tgl_terbit: String = "",
    val file_path: String? = null,
    val file_url: String? = null,
    val created_at: String? = null,
    val status_pembayaran: String? = null,
    val jumlah: Int? = null,
    val kode_qris: String? = null,
    val tgl_bayar: String? = null,
    val verified_at: String? = null,
    val id_user: Int? = null,
    val nama_usaha: String? = null,
    val jenis_usaha: String? = null,
    val nama_tenant: String? = null,
    val nama_event: String? = null,
    val tgl_mulai: String? = null,
    val tgl_selesai: String? = null,
    val lokasi: String? = null,
    val kode_lapak: String? = null,
    val blok: String? = null,
)
