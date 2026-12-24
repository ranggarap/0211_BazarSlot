package com.example.bazarslot.modeldata

/** Data tagihan pembayaran sewa lapak beserta bukti bayar. */
data class PembayaranDto(
    val id_pembayaran: Int = 0,
    val id_pendaftaran: Int = 0,
    val jumlah: Int = 0,
    val kode_qris: String? = null,
    val bukti_bayar: String? = null,
    val bukti_bayar_url: String? = null,
    val tgl_bayar: String? = null,
    val status: String = "BELUM_BAYAR",
    val verified_by: Int? = null,
    val verified_at: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
    val id_user: Int? = null,
    val nama_usaha: String? = null,
    val jenis_usaha: String? = null,
    val id_event: Int? = null,
    val id_lapak: Int? = null,
    val nama_tenant: String? = null,
    val nama_event: String? = null,
    val kode_lapak: String? = null,
    val id_dokumen: Int? = null,
)

/** Data QRIS untuk satu tagihan (gambar aktif + instruksi pembayaran). */
data class QrisPembayaranDto(
    val id_pembayaran: Int = 0,
    val jumlah: Int = 0,
    val kode_qris: String? = null,
    val status: String? = null,
    val instruksi: List<String>? = null,
    val gambar_url: String? = null,
    val qris_gambar_url: String? = null,
)

/** Data gambar QRIS aktif yang dikelola Admin. */
data class QrisDto(
    val id_qris: Int? = null,
    val kode_qris: String? = null,
    val gambar: String? = null,
    val gambar_url: String? = null,
    val aktif: Int = 0,
    val created_at: String? = null,
    val updated_at: String? = null,
)
