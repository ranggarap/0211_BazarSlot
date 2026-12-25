package com.example.bazarslot.view

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bazarslot.ui.theme.GrayContainer
import com.example.bazarslot.ui.theme.RedContainer
import com.example.bazarslot.ui.theme.RedOnContainer
import com.example.bazarslot.viewmodel.ListUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

@Composable
fun ErrorBanner(message: String?, modifier: Modifier = Modifier) {
    if (message.isNullOrBlank()) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RedContainer,
        shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.ukuran_12dp), vertical = dimensionResource(R.dimen.ukuran_10dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = stringResource(R.string.kesalahan),
                tint = RedOnContainer,
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_20dp)),
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
            Text(message, color = RedOnContainer, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    var visible by remember { mutableStateOf(false) }
    AppTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        error = error,
        enabled = enabled,
        isPassword = !visible,
        trailing = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) stringResource(R.string.sembunyikan_kata_sandi) else stringResource(R.string.tampilkan_kata_sandi),
                )
            }
        },
    )
}

/**
 * Kerangka standar layar daftar: memuat, kosong, gagal + Coba Lagi, serta muat berikutnya.
 */
@Composable
fun <T> ListStateContent(
    state: ListUiState<T>,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    emptyActionLabel: String? = null,
    onEmptyAction: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(dimensionResource(R.dimen.ukuran_12dp)),
    header: (@Composable () -> Unit)? = null,
    itemKey: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
) {
    when {
        state.loading && state.items.isEmpty() -> LoadingView(modifier = modifier)
        state.error != null && state.items.isEmpty() -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            ErrorView(message = state.error, onRetry = onRetry)
        }
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_10dp)),
        ) {
            if (header != null) {
                item(key = "header") { header() }
            }
            if (state.items.isEmpty()) {
                item(key = "empty") {
                    EmptyView(
                        message = emptyMessage,
                        actionLabel = emptyActionLabel,
                        onAction = onEmptyAction,
                    )
                }
            }
            items(
                items = state.items,
                key = itemKey?.let { key -> { item: T -> key(item) } },
            ) { item ->
                itemContent(item)
            }
            if (state.loadingMore) {
                item(key = "loading_more") {
                    Box(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.ukuran_12dp)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.ukuran_26dp)), strokeWidth = dimensionResource(R.dimen.ukuran_2_5dp))
                    }
                }
            } else if (state.hasMore) {
                item(key = "load_more") {
                    OutlinedButton(
                        onClick = onLoadMore,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.muat_lebih_banyak)) }
                }
            }
        }
    }
}

@Composable
fun LocalImage(
    file: File?,
    modifier: Modifier = Modifier,
    contentDescription: String? = stringResource(R.string.pratinjau_gambar),
) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = file?.absolutePath, key2 = file?.lastModified(), key3 = file?.length()) {
        value = if (file == null || !file.exists()) null else withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                var sample = 1
                while (bounds.outWidth / sample > 1400 || bounds.outHeight / sample > 1400) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(file.absolutePath, options)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)))
            .background(GrayContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text(stringResource(R.string.pratinjau_gambar_belum_tersedia), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Pratinjau berkas lokal: PDF dirender dengan PdfRenderer, gambar didekode dari berkas. */
@Composable
fun LocalFilePreview(
    file: File?,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.pratinjau_berkas),
) {
    if (file == null || !file.exists()) return
    val isPdf = file.name.endsWith(".pdf", ignoreCase = true)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(
                file.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_6dp)))
        if (isPdf) {
            PdfPreview(file)
        } else {
            LocalImage(file, Modifier.fillMaxWidth().height(dimensionResource(R.dimen.ukuran_320dp)))
        }
    }
}
