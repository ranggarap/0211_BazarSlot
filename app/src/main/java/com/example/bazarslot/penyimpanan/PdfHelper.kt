package com.example.bazarslot.penyimpanan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.bazarslot.modeldata.DokumenDto
import com.example.bazarslot.bantuan.formatRupiah
import java.io.File
import java.io.FileOutputStream

/**
 * REQ-60: aplikasi menyusun PDF gabungan dengan PdfDocument dan menyimpannya
 * di filesDir/dokumen. Salinan lokal inilah yang dibagikan dan diunggah ke server.
 */
class PdfHelper(private val context: Context) {

    val dokumenDir: File
        get() = File(context.filesDir, "dokumen").apply { mkdirs() }

    fun localFileFor(nomorDokumen: String): File =
        File(dokumenDir, namaBerkas(nomorDokumen))

    fun localFileFor(dokumen: DokumenDto): File = localFileFor(dokumen.nomor_dokumen)

    fun hasLocalCopy(nomorDokumen: String?): Boolean {
        if (nomorDokumen.isNullOrBlank()) return false
        return localFileFor(nomorDokumen).let { it.exists() && it.length() > 0 }
    }

    fun generate(dokumen: DokumenDto): File {
        val output = localFileFor(dokumen)
        writePdf(dokumen, output)
        return output
    }

    fun saveBytes(dokumen: DokumenDto, bytes: ByteArray): File {
        val output = localFileFor(dokumen)
        output.outputStream().use { it.write(bytes) }
        return output
    }

    fun deleteLocalCopy(nomorDokumen: String): Boolean {
        clearPending(nomorDokumen)
        val file = localFileFor(nomorDokumen)
        return if (file.exists()) file.delete() else false
    }

    /* Penanda bahwa salinan lokal belum berhasil diunggah ke server (tombol Unggah Ulang). */
    private fun pendingMarker(nomor: String): File = File(dokumenDir, "${namaBerkas(nomor)}.pending")

    fun markPending(nomorDokumen: String) {
        try {
            pendingMarker(nomorDokumen).writeText(System.currentTimeMillis().toString())
        } catch (_: Exception) {
        }
    }

    fun isPending(nomorDokumen: String?): Boolean {
        if (nomorDokumen.isNullOrBlank()) return false
        return pendingMarker(nomorDokumen).exists()
    }

    fun clearPending(nomorDokumen: String) {
        try {
            val marker = pendingMarker(nomorDokumen)
            if (marker.exists()) marker.delete()
        } catch (_: Exception) {
        }
    }

    private fun namaBerkas(nomor: String): String {
        val aman = nomor.replace(Regex("[^A-Za-z0-9._-]"), "-").trim('-').ifBlank { "dokumen" }
        return "$aman.pdf"
    }

    private fun writePdf(d: DokumenDto, output: File) {
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas: Canvas = page.canvas
        var y = 54f

        val paint = Paint().apply { isAntiAlias = true; color = 0xFF1B1B1B.toInt() }
        val titlePaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF1B5E20.toInt()
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val boldPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF1B1B1B.toInt()
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            isAntiAlias = true
            color = 0xFF1B1B1B.toInt()
            textSize = 11f
            typeface = Typeface.DEFAULT
        }

        fun newPageIfNeeded(needed: Float) {
            if (y + needed > pageHeight - 50f) {
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = 54f
            }
        }

        fun drawWrapped(text: String, paintUsed: Paint = bodyPaint, indent: Float = 0f) {
            val maxWidth = pageWidth - 100f - indent
            var rest = text.ifEmpty { " " }
            while (rest.isNotEmpty()) {
                val count = paintUsed.breakText(rest, true, maxWidth, null).coerceAtLeast(1)
                val line = rest.substring(0, count)
                rest = rest.substring(count)
                newPageIfNeeded(16f)
                canvas.drawText(line, 50f + indent, y, paintUsed)
                y += 16f
            }
        }

        fun drawGap(height: Float = 8f) {
            y += height
        }

        drawWrapped("BUKTI PEMBAYARAN & SURAT IZIN BERJUALAN", titlePaint)
        drawGap(4f)
        drawWrapped("Dokumen resmi BazarSlot", bodyPaint)
        drawGap(8f)
        drawLine(canvas, 50f, y, pageWidth - 50f, y, 0xFF1B5E20.toInt())
        drawGap(14f)

        drawWrapped("Nomor Dokumen : ${d.nomor_dokumen}", boldPaint)
        drawWrapped("Tanggal Terbit : ${d.tgl_terbit}", bodyPaint)
        drawWrapped("Jenis Dokumen : ${if (d.jenis == "TERBIT_ULANG") "Terbit Ulang" else "Asli"}", bodyPaint)
        drawGap()

        drawWrapped("A. RINGKASAN TRANSAKSI", boldPaint)
        drawWrapped("Nama Tenant : ${d.nama_tenant.orEmpty()}", bodyPaint)
        drawWrapped("Nama Usaha : ${d.nama_usaha.orEmpty()}", bodyPaint)
        drawWrapped("Jenis Usaha : ${d.jenis_usaha.orEmpty()}", bodyPaint)
        drawWrapped("Event : ${d.nama_event.orEmpty()}", bodyPaint)
        drawWrapped("Periode : ${d.tgl_mulai.orEmpty()} s.d. ${d.tgl_selesai.orEmpty()}", bodyPaint)
        drawWrapped("Lokasi : ${d.lokasi.orEmpty()}", bodyPaint)
        drawWrapped("Lapak : ${d.kode_lapak.orEmpty()} (Blok ${d.blok ?: "-"})", bodyPaint)
        drawWrapped("Jumlah Pembayaran : ${formatRupiah(d.jumlah ?: 0)}", bodyPaint)
        drawWrapped("Kode QRIS : ${d.kode_qris ?: "-"}", bodyPaint)
        drawWrapped("Status Pembayaran : LUNAS", boldPaint)
        drawWrapped("Waktu Bayar : ${d.tgl_bayar ?: "-"}", bodyPaint)
        drawWrapped("Waktu Verifikasi : ${d.verified_at ?: "-"}", bodyPaint)
        drawGap()

        drawWrapped("B. SURAT IZIN BERJUALAN", boldPaint)
        drawWrapped(
            "Menyatakan bahwa Tenant ${d.nama_usaha.orEmpty()} diizinkan berjualan pada Event " +
                "${d.nama_event.orEmpty()} di Lapak ${d.kode_lapak.orEmpty()} " +
                "(Blok ${d.blok ?: "-"}) sesuai ketentuan yang ditetapkan oleh panitia BazarSlot.",
            bodyPaint,
        )
        drawGap(12f)
        drawWrapped("Dokumen ini diterbitkan otomatis oleh aplikasi BazarSlot. Simpan dokumen ini sebagai bukti resmi.", bodyPaint)

        document.finishPage(page)
        FileOutputStream(output).use { document.writeTo(it) }
        document.close()
    }

    private fun drawLine(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, color: Int) {
        val paint = Paint().apply { this.color = color; strokeWidth = 1.2f }
        canvas.drawLine(x1, y1, x2, y2, paint)
    }
}
