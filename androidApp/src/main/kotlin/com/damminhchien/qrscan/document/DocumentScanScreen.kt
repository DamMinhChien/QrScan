package com.damminhchien.qrscan.document

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.ui.AppCard
import com.damminhchien.qrscan.ui.AppTopBar
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.EmptyState
import com.damminhchien.qrscan.ui.InfoChip
import com.damminhchien.qrscan.ui.PrimaryButton
import com.damminhchien.qrscan.ui.SecondaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ROTATE_STEP_DEGREES = 90
private const val FULL_CIRCLE_DEGREES = 360
private const val PDF_MIME_TYPE = "application/pdf"
private const val PDF_EXTENSION = ".pdf"
private val ThumbnailWidth = 64.dp
private val ThumbnailHeight = 84.dp
private val ThumbnailRadius = 10.dp

/** Màn quét tài liệu ngoại tuyến: chụp/chọn nhiều trang, xoay, lọc tương phản, xuất PDF A4 và chia sẻ. */
class DocumentScanScreen : Screen {

    @Suppress("CyclomaticComplexMethod")
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val defaultName = stringResource(R.string.doc_default_filename)

        var pages by remember { mutableStateOf(emptyList<DocumentPage>()) }
        var nextId by remember { mutableLongStateOf(1L) }
        var enhanceContrast by remember { mutableStateOf(false) }
        var fileName by rememberSaveable { mutableStateOf(defaultName) }
        var isExporting by remember { mutableStateOf(false) }
        var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

        val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
            val uri = pendingPhotoUri
            pendingPhotoUri = null
            if (captured && uri != null) {
                pages = pages + DocumentPage(id = nextId++, uri = uri)
            }
        }
        val pickPhotosLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
                if (uris.isNotEmpty()) {
                    val added = uris.map { uri -> DocumentPage(id = nextId++, uri = uri) }
                    pages = pages + added
                }
            }
        val savePdfLauncher =
            rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(PDF_MIME_TYPE)) { targetUri ->
                if (targetUri == null || pages.isEmpty()) return@rememberLauncherForActivityResult
                scope.launch {
                    isExporting = true
                    val saved = withContext(Dispatchers.IO) {
                        val file = buildPdfFile(context, pages, fileName, enhanceContrast) ?: return@withContext false
                        copyPdfToUri(context, file, targetUri)
                    }
                    isExporting = false
                    val msg = if (saved) R.string.doc_save_success else R.string.doc_save_failed
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            AppTopBar(title = stringResource(R.string.doc_screen_title), onBack = { navigator.pop() })
            CaptureActionRow(
                onTakePhoto = {
                    val uri = createTempPhotoUri(context)
                    if (uri != null) {
                        pendingPhotoUri = uri
                        takePictureLauncher.launch(uri)
                    } else {
                        Toast.makeText(context, R.string.doc_photo_capture_failed, Toast.LENGTH_SHORT).show()
                    }
                },
                onPickPhotos = {
                    pickPhotosLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding),
            )
            DocumentPageList(
                pages = pages,
                enhanceContrast = enhanceContrast,
                onRotate = { id ->
                    pages = pages.map { page ->
                        if (page.id == id) page.copy(rotationDegrees = (page.rotationDegrees + ROTATE_STEP_DEGREES) % FULL_CIRCLE_DEGREES)
                        else page
                    }
                },
                onDelete = { id -> pages = pages.filterNot { it.id == id } },
                modifier = Modifier.weight(1f),
            )
            ExportControlsCard(
                pageCount = pages.size,
                enhanceContrast = enhanceContrast,
                fileName = fileName,
                isExporting = isExporting,
                onToggleContrast = { enhanceContrast = it },
                onFileNameChange = { fileName = it },
                onSharePdf = {
                    if (pages.isEmpty() || isExporting) return@ExportControlsCard
                    scope.launch {
                        isExporting = true
                        val file =
                            withContext(Dispatchers.IO) { buildPdfFile(context, pages, fileName, enhanceContrast) }
                        isExporting = false
                        if (file == null || !sharePdfFile(context, file)) {
                            Toast.makeText(context, R.string.doc_export_failed, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSavePdf = {
                    if (pages.isNotEmpty() && !isExporting) {
                        savePdfLauncher.launch("${sanitizePdfFileName(fileName)}$PDF_EXTENSION")
                    }
                },
                modifier = Modifier.padding(horizontal = Dimens.ScreenPadding, vertical = Dimens.GapMedium),
            )
        }
    }
}

@Composable
private fun CaptureActionRow(
    onTakePhoto: () -> Unit,
    onPickPhotos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = Dimens.GapMedium),
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
    ) {
        SecondaryButton(
            text = stringResource(R.string.doc_take_photo),
            onClick = onTakePhoto,
            icon = Icons.Rounded.CameraAlt,
            modifier = Modifier.weight(1f),
        )
        SecondaryButton(
            text = stringResource(R.string.doc_pick_photos),
            onClick = onPickPhotos,
            icon = Icons.Rounded.PhotoLibrary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DocumentPageList(
    pages: List<DocumentPage>,
    enhanceContrast: Boolean,
    onRotate: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        if (pages.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.doc_empty_title),
                message = stringResource(R.string.doc_empty_message),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Dimens.ScreenPadding, vertical = Dimens.GapSmall),
                verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
            ) {
                item {
                    InfoChip(
                        text = stringResource(R.string.doc_page_count, pages.size),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                itemsIndexed(pages, key = { _, page -> page.id }) { index, page ->
                    DocumentPageCard(
                        pageNumber = index + 1,
                        page = page,
                        enhanceContrast = enhanceContrast,
                        onRotate = { onRotate(page.id) },
                        onDelete = { onDelete(page.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentPageCard(
    pageNumber: Int,
    page: DocumentPage,
    enhanceContrast: Boolean,
    onRotate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preview by produceState<Bitmap?>(initialValue = null, page.uri, page.rotationDegrees, enhanceContrast) {
        value = withContext(Dispatchers.IO) { loadPreviewBitmap(context, page, enhanceContrast) }
    }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(Dimens.GapMedium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
        ) {
            PageThumbnail(bitmap = preview)
            Text(
                text = stringResource(R.string.doc_page_label, pageNumber),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onRotate, modifier = Modifier.size(Dimens.MinTouch)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                    contentDescription = stringResource(R.string.doc_rotate_page),
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(Dimens.MinTouch)) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.doc_delete_page),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun PageThumbnail(bitmap: Bitmap?, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(ThumbnailRadius)
    Box(
        modifier = modifier
            .size(width = ThumbnailWidth, height = ThumbnailHeight)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExportControlsCard(
    pageCount: Int,
    enhanceContrast: Boolean,
    fileName: String,
    isExporting: Boolean,
    onToggleContrast: (Boolean) -> Unit,
    onFileNameChange: (String) -> Unit,
    onSharePdf: () -> Unit,
    onSavePdf: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(Dimens.CardPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.GapMedium),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.doc_enhance_contrast),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = stringResource(R.string.doc_enhance_contrast_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = enhanceContrast, onCheckedChange = onToggleContrast)
            }
            OutlinedTextField(
                value = fileName,
                onValueChange = onFileNameChange,
                label = { Text(stringResource(R.string.doc_filename_label)) },
                singleLine = true,
                shape = RoundedCornerShape(Dimens.FieldRadius),
                modifier = Modifier.fillMaxWidth(),
            )
            PrimaryButton(
                text = if (isExporting) stringResource(R.string.doc_exporting) else stringResource(R.string.doc_export_share),
                onClick = onSharePdf,
                icon = Icons.Rounded.Share,
                enabled = pageCount > 0 && !isExporting,
            )
            if (pageCount > 0 && !isExporting) {
                SecondaryButton(
                    text = stringResource(R.string.doc_save_as),
                    onClick = onSavePdf,
                    icon = Icons.Rounded.SaveAlt,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
