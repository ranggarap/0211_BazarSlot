package com.example.bazarslot.viewmodel

/** Keadaan standar sebuah layar daftar: memuat, kosong, gagal, dan muat berikutnya. */
data class ListUiState<T>(
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val items: List<T> = emptyList(),
    val error: String? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val total: Int = 0,
) {
    val hasMore: Boolean get() = page < totalPages
}

enum class LoadState { LOADING, SUCCESS, ERROR }

fun validationError(errors: Map<String, String>?): String? =
    errors?.values?.firstOrNull { it.isNotBlank() }
