package com.example.bazarslot.view

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bazarslot.apiservice.KonfigurasiApi
import com.example.bazarslot.repositori.AplikasiBazarSlot
import com.example.bazarslot.ui.theme.AmberContainer
import com.example.bazarslot.ui.theme.AmberOnContainer
import com.example.bazarslot.ui.theme.BlueContainer
import com.example.bazarslot.ui.theme.BlueOnContainer
import com.example.bazarslot.ui.theme.GrayContainer
import com.example.bazarslot.ui.theme.GrayOnContainer
import com.example.bazarslot.ui.theme.GreenContainer
import com.example.bazarslot.ui.theme.GreenOnContainer
import com.example.bazarslot.ui.theme.RedContainer
import com.example.bazarslot.ui.theme.RedOnContainer
import com.example.bazarslot.bantuan.PickedFile
import com.example.bazarslot.bantuan.queryPickedFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.dimensionResource
import com.example.bazarslot.R

/** Host Snackbar global yang dipasang pada setiap Scaffold layar. */
val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState> {
    error("LocalSnackbarHostState belum disediakan")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.kembali))
                        }
                    }
                },
                actions = { actions() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White,
                ),
            )
        },
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = { SnackbarHost(hostState = LocalSnackbarHostState.current) },
        containerColor = MaterialTheme.colorScheme.background,
        content = content,
    )
}

@Composable
fun LoadingView(modifier: Modifier = Modifier, text: String = stringResource(R.string.memuat_data)) {
    Column(
        modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.ukuran_24dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_12dp)))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ErrorView(message: String, onRetry: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(dimensionResource(R.dimen.ukuran_24dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Default.Warning,
            contentDescription = stringResource(R.string.gagal),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_44dp)),
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_10dp)))
        Text(stringResource(R.string.terjadi_kendala), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_12dp)))
            OutlinedButton(onClick = onRetry) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
                Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
                Text(stringResource(R.string.coba_lagi))
            }
        }
    }
}

@Composable
fun EmptyView(message: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        modifier = modifier.fillMaxWidth().padding(dimensionResource(R.dimen.ukuran_28dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.belum_ada_data), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_4dp)))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_12dp)))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
fun statusColors(status: String?): Pair<Color, Color> = when (status?.uppercase()) {
    "PUBLISHED", "TERSEDIA", "DITERIMA", "LUNAS", "ADMIN", "ASLI" -> GreenContainer to GreenOnContainer
    "DRAFT", "DIPESAN", "MENUNGGU", "MENUNGGU_VERIFIKASI", "TERBIT_ULANG" -> AmberContainer to AmberOnContainer
    "DIBAYAR" -> BlueContainer to BlueOnContainer
    "DITOLAK", "DIBATALKAN", "NONAKTIF", "CLOSED" -> RedContainer to RedOnContainer
    else -> GrayContainer to GrayOnContainer
}

@Composable
fun StatusBadge(status: String?, modifier: Modifier = Modifier, label: String? = null) {
    val (bg, fg) = statusColors(status)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = dimensionResource(R.dimen.ukuran_10dp), vertical = dimensionResource(R.dimen.ukuran_4dp)),
    ) {
        Text(
            label ?: com.example.bazarslot.bantuan.statusLabel(status),
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.ukuran_1dp)),
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.ukuran_14dp))) {
            if (title != null) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(dimensionResource(R.dimen.ukuran_8dp)))
            }
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String?, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.ukuran_4dp)), verticalAlignment = Alignment.Top) {
        Text(
            label,
            modifier = Modifier.width(dimensionResource(R.dimen.ukuran_130dp)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            value?.takeIf { it.isNotBlank() } ?: "-",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    hint: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: androidx.compose.ui.text.input.ImeAction = androidx.compose.ui.text.input.ImeAction.Default,
    keyboardActions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
    isPassword: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            isError = error != null,
            singleLine = singleLine,
            minLines = if (singleLine) 1 else minLines,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = keyboardActions,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else visualTransformation,
            trailingIcon = trailing,
            supportingText = when {
                error != null -> ({ Text(error) })
                hint != null -> ({ Text(hint) })
                else -> null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    label: String,
    options: List<Pair<String, String>>,
    selectedValue: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedValue }?.second ?: ""
    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        onSelect(value)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
fun DateField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    enabled: Boolean = true,
) {
    val context = LocalContext.current
    val calendar = remember(value) {
        Calendar.getInstance().apply {
            val parts = value.split("-")
            if (parts.size == 3) {
                parts[0].toIntOrNull()?.let { set(Calendar.YEAR, it) }
                parts[1].toIntOrNull()?.let { set(Calendar.MONTH, it - 1) }
                parts[2].toIntOrNull()?.let { set(Calendar.DAY_OF_MONTH, it) }
            }
        }
    }
    val showPicker = {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                onValueChange(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
        ).show()
    }
    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            isError = error != null,
            supportingText = if (error != null) ({ Text(error) }) else null,
            trailingIcon = {
                IconButton(onClick = showPicker, enabled = enabled) {
                    Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pilih_tanggal))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        if (enabled) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(end = dimensionResource(R.dimen.ukuran_48dp))
                    .clickable(onClick = showPicker),
            )
        }
    }
}

@Composable
fun StatusFilterChips(
    options: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.ukuran_8dp)),
        contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.ukuran_2dp)),
    ) {
        items(items = options) { (value, label) ->
            val isSelected = selected == value
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(if (value.isEmpty()) null else value) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String = stringResource(R.string.ya_lanjutkan),
    dismissLabel: String = stringResource(R.string.batal),
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onConfirm()
                },
                colors = if (destructive) ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error) else ButtonDefaults.textButtonColors(),
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } },
    )
}

@Composable
fun rememberFilePicker(mimeTypes: Array<String>, onPicked: (PickedFile) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            onPicked(queryPickedFile(context, uri))
        }
    }
    return { launcher.launch(mimeTypes) }
}

@Composable
fun FilePickerButton(
    label: String,
    pickedName: String?,
    onClick: () -> Unit,
    onClear: (() -> Unit)? = null,
    helperText: String? = null,
    error: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)))
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_6dp)))
            Text(if (pickedName == null) label else stringResource(R.string.ganti, pickedName), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (pickedName != null && onClear != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.berkas_dipilih, pickedName), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = onClear) { Icon(Icons.Default.Close, contentDescription = stringResource(R.string.hapus_pilihan)) }
            }
        } else if (helperText != null) {
            Text(helperText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

private fun loadBitmapFromUrl(url: String, client: okhttp3.OkHttpClient): Bitmap? {
    return try {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val bytes = response.body?.bytes() ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val maxSide = 1400
            var sample = 1
            while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) {
                sample *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    onClick: (() -> Unit)? = null,
) {
    val app = LocalContext.current.applicationContext as AplikasiBazarSlot
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = url) {
        value = if (url.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            loadBitmapFromUrl(url, app.container.okHttpClient)?.asImageBitmap()
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)))
            .background(GrayContainer)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale,
            )
        } else {
            Icon(
                Icons.Default.Image,
                contentDescription = contentDescription ?: stringResource(R.string.gambar_belum_tersedia),
                tint = GrayOnContainer,
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_36dp)),
            )
        }
    }
}

@Composable
fun PdfPreview(file: File?, modifier: Modifier = Modifier) {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = file?.absolutePath, key2 = file?.lastModified(), key3 = file?.length()) {
        value = if (file == null || !file.exists()) null else withContext(Dispatchers.IO) {
            try {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        if (renderer.pageCount <= 0) return@use null
                        renderer.openPage(0).use { page ->
                            val width = 900
                            val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bmp.asImageBitmap()
                        }
                    }
                }
            } catch (_: Exception) {
                null
            }
        }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.ukuran_320dp))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ukuran_10dp)))
            .background(GrayContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!,
                contentDescription = stringResource(R.string.pratinjau_dokumen_pdf),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text(stringResource(R.string.pratinjau_pdf_belum_tersedia), color = GrayOnContainer, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled && !loading,
        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.ukuran_12dp)),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_18dp)),
                strokeWidth = dimensionResource(R.dimen.ukuran_2dp),
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.ukuran_8dp)))
            Text(stringResource(R.string.memproses))
        } else {
            Text(text)
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.ukuran_12dp)),
        border = BorderStroke(dimensionResource(R.dimen.ukuran_1dp), MaterialTheme.colorScheme.primary),
    ) { Text(text) }
}

@Composable
fun AppLogo(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(dimensionResource(R.dimen.ukuran_72dp)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ukuran_20dp)),
        color = MaterialTheme.colorScheme.primary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.bs), color = Color.White, style = MaterialTheme.typography.titleLarge)
        }
    }
}
