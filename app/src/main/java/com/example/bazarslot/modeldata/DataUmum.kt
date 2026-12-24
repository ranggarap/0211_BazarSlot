package com.example.bazarslot.modeldata

/** Bentuk umum respons API: { success, message, data, meta?, errors? }. */
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val meta: Meta? = null,
    val errors: Map<String, String>? = null,
)

/** Metadata pagination pada respons daftar. */
data class Meta(
    val page: Int = 1,
    val limit: Int = 20,
    val total: Int = 0,
    val total_pages: Int = 1,
)
