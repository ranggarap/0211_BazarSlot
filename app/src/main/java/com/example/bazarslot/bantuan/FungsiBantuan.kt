package com.example.bazarslot.bantuan

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int?): String {
    val number = value ?: 0
    val formatter = NumberFormat.getIntegerInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(number)}"
}

fun statusLabel(status: String?): String = when (status?.uppercase()) {
    "ADMIN" -> "Admin"
    "TENANT" -> "Tenant"
    "DRAFT" -> "Draf"
    "PUBLISHED" -> "Dibuka"
    "CLOSED" -> "Ditutup"
    "TERSEDIA" -> "Tersedia"
    "DIPESAN" -> "Dipesan"
    "DIBAYAR" -> "Dibayar"
    "NONAKTIF" -> "Nonaktif"
    "MENUNGGU" -> "Menunggu"
    "DITERIMA" -> "Diterima"
    "DITOLAK" -> "Ditolak"
    "DIBATALKAN" -> "Dibatalkan"
    "BELUM_BAYAR" -> "Belum Bayar"
    "MENUNGGU_VERIFIKASI" -> "Menunggu Verifikasi"
    "LUNAS" -> "Lunas"
    "ASLI" -> "Asli"
    "TERBIT_ULANG" -> "Terbit Ulang"
    else -> status?.replace('_', ' ')?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "-"
}

fun formatTanggal(tanggal: String?): String {
    if (tanggal.isNullOrBlank()) return "-"
    val bersih = tanggal.substring(0, minOf(10, tanggal.length))
    val parts = bersih.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else tanggal
}

data class PickedFile(
    val uri: Uri,
    val name: String,
    val size: Long,
    val mime: String?,
)

fun queryPickedFile(context: Context, uri: Uri): PickedFile {
    var name: String? = null
    var size = -1L
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIndex >= 0) name = cursor.getString(nameIndex)
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
        }
    }
    var mime = context.contentResolver.getType(uri)
    if (name.isNullOrBlank()) {
        name = "berkas_${System.currentTimeMillis()}"
    }
    if (mime.isNullOrBlank()) {
        mime = when (name.substringAfterLast('.', "").lowercase()) {
            "pdf" -> "application/pdf"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            else -> "application/octet-stream"
        }
    }
    if (size < 0) {
        size = try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }
    return PickedFile(uri, name, size, mime)
}

fun copyPickedToCache(context: Context, picked: PickedFile, folder: String = "uploads"): File {
    val dir = File(context.cacheDir, folder).apply { mkdirs() }
    val safeName = picked.name.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "berkas_${System.currentTimeMillis()}" }
    val out = File(dir, "${System.currentTimeMillis()}_$safeName")
    context.contentResolver.openInputStream(picked.uri)?.use { input ->
        out.outputStream().use { output -> input.copyTo(output) }
    }
    return out
}

fun validasiBerkas(picked: PickedFile, allowedExt: List<String>, maxMb: Int): String? {
    val ext = picked.name.substringAfterLast('.', "").lowercase()
    if (ext !in allowedExt) {
        return "Format berkas harus ${allowedExt.joinToString(", ") { it.uppercase() }}."
    }
    if (picked.size > maxMb * 1024L * 1024L) {
        return "Ukuran berkas maksimal $maxMb MB."
    }
    return null
}

fun uriForFile(context: Context, file: File): Uri =
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

fun openLocalFile(context: Context, file: File, mime: String) {
    val uri = uriForFile(context, file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mime)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

fun shareLocalFile(context: Context, file: File, mime: String, title: String = "Bagikan dokumen") {
    val uri = uriForFile(context, file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun isEmailValid(value: String): Boolean =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(value.trim())
