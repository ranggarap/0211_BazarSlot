package com.example.bazarslot.modeldata

/** Data akun pengguna (Admin atau Tenant). */
data class UserDto(
    val id: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "TENANT",
    val no_hp: String? = null,
    val nama_usaha: String? = null,
    val status_aktif: Int = 1,
    val created_at: String? = null,
)
