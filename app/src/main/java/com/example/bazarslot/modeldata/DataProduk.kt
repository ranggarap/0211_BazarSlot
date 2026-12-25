package com.example.bazarslot.modeldata

/** Data produk yang dijual Tenant pada suatu pendaftaran. */
data class ProdukDto(
    val id_produk: Int = 0,
    val id_pendaftaran: Int = 0,
    val nama_produk: String = "",
    val kategori: String? = null,
    val deskripsi: String? = null,
    val harga: Int = 0,
    val stok: Int = 0,
    val gambar: String? = null,
    val gambar_url: String? = null,
    val id_user: Int? = null,
    val nama_usaha: String? = null,
    val status_pendaftaran: String? = null,
)
