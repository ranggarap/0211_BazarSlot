package com.example.bazarslot.modeldata

/** Data lapak pada suatu event. */
data class LapakDto(
    val id_lapak: Int = 0,
    val id_event: Int = 0,
    val kode_lapak: String = "",
    val blok: String? = null,
    val ukuran: String? = null,
    val biaya_sewa: Int = 0,
    val fasilitas: String? = null,
    val status: String = "TERSEDIA",
    val gambar: String? = null,
    val gambar_url: String? = null,
    val nama_event: String? = null,
    val status_event: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null,
)

/** Satu lapak pada data peta/denah. */
data class PetaLapakItem(
    val id_lapak: Int = 0,
    val kode_lapak: String = "",
    val ukuran: String? = null,
    val status: String = "TERSEDIA",
    val biaya_sewa: Int = 0,
)

/** Kelompok lapak per blok pada data peta/denah. */
data class PetaBlok(
    val blok: String = "",
    val kode_lapak: List<String>? = null,
    val jumlah: Int = 0,
    val lapak: List<PetaLapakItem>? = null,
)

/** Respons GET /lapak/peta?event_id=. */
data class PetaData(
    val event_id: Int? = null,
    val peta: List<PetaBlok>? = null,
)
