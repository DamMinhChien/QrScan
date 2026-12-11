package com.damminhchien.qrscan.scan

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.damminhchien.qrscan.R
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.concurrent.ExecutionException
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "ScanCamera"
private const val SURFACE_ALPHA = 0.8f
private const val FRAME_ALPHA = 0.85f
private val BottomBarPadding = 32.dp
private val ViewfinderSize = 240.dp
private val ViewfinderCorner = 24.dp
private val ViewfinderStroke = 3.dp
private val UnavailablePadding = 32.dp

/**
 * Xem trước camera + quét liên tục. [onScanResult] chạy tuần tự: trong lúc nó chưa xong thì các mã đọc thêm
 * bị bỏ qua, xong là quét tiếp (kể cả khi nó không mở màn hình mới). Rời màn hình là tháo camera và đóng ML Kit.
 */
@Composable
internal fun ScanCameraContent(
    onScanResult: suspend (ScannedCode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reader = remember { BarcodeReader() }
    val busy = remember { AtomicBoolean(false) }
    val currentOnScanResult by rememberUpdatedState(onScanResult)
    var camera by remember { mutableStateOf<Camera?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var isTorchOn by remember { mutableStateOf(value = false) }
    var cameraUnavailable by remember { mutableStateOf(value = false) }

    val handleCode: (ScannedCode) -> Unit = { code ->
        if (busy.compareAndSet(false, true)) {
            scope.launch {
                try {
                    currentOnScanResult(code)
                } finally {
                    busy.set(false)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraProvider?.unbindAll()
            reader.close()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) readPhoto(context, reader, uri, handleCode)
    }

    Box(modifier = modifier.fillMaxSize()) {
        CameraPreview(
            analyzer = remember { BarcodeAnalyzer(reader, handleCode) },
            onUnavailable = { cameraUnavailable = true },
            onBind = { provider, bound ->
                cameraProvider = provider
                camera = bound
            },
            modifier = Modifier.fillMaxSize(),
        )
        if (cameraUnavailable) {
            Text(
                text = stringResource(R.string.camera_unavailable),
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = UnavailablePadding),
            )
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(ViewfinderSize)
                    .border(ViewfinderStroke, Color.White.copy(alpha = FRAME_ALPHA), RoundedCornerShape(ViewfinderCorner)),
            )
        }
        ScanControls(
            hasFlash = camera?.cameraInfo?.hasFlashUnit() == true,
            isTorchOn = isTorchOn,
            onToggleTorch = {
                isTorchOn = !isTorchOn
                camera?.cameraControl?.enableTorch(isTorchOn)
            },
            onPickPhoto = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun CameraPreview(
    analyzer: ImageAnalysis.Analyzer,
    onBind: (ProcessCameraProvider, Camera) -> Unit,
    onUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener(
                {
                    // Máy không có camera (máy ảo, một số máy tính bảng) làm get() ném ExecutionException.
                    val provider = try {
                        providerFuture.get()
                    } catch (e: ExecutionException) {
                        Log.w(TAG, "Không khởi tạo được camera", e)
                        null
                    }
                    if (provider == null) {
                        onUnavailable()
                    } else {
                        bindCamera(provider, lifecycleOwner, previewView, analyzer, onBind, ctx)
                    }
                },
                ContextCompat.getMainExecutor(ctx),
            )
            previewView
        },
        modifier = modifier,
    )
}

private fun bindCamera(
    provider: ProcessCameraProvider,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    analyzer: ImageAnalysis.Analyzer,
    onBind: (ProcessCameraProvider, Camera) -> Unit,
    context: Context,
) {
    val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
    val imageAnalysis = ImageAnalysis.Builder()
        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        .build()
        .also { it.setAnalyzer(ContextCompat.getMainExecutor(context), analyzer) }
    try {
        provider.unbindAll()
        val camera = provider.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            imageAnalysis,
        )
        onBind(provider, camera)
    } catch (e: IllegalArgumentException) {
        // Máy không có camera sau hoặc cấu hình use case không được hỗ trợ.
        Log.e(TAG, "Không gắn được camera", e)
    }
}

@Composable
private fun ScanControls(
    hasFlash: Boolean,
    isTorchOn: Boolean,
    onToggleTorch: () -> Unit,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = BottomBarPadding),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (hasFlash) {
            ControlButton(onClick = onToggleTorch) {
                Icon(
                    imageVector = if (isTorchOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                    contentDescription = stringResource(R.string.flash_toggle),
                )
            }
        }
        ControlButton(onClick = onPickPhoto) {
            Icon(
                imageVector = Icons.Filled.PhotoLibrary,
                contentDescription = stringResource(R.string.select_photo),
            )
        }
    }
}

@Composable
private fun ControlButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = SURFACE_ALPHA),
    ) {
        IconButton(onClick = onClick, content = content)
    }
}

private fun readPhoto(context: Context, reader: BarcodeReader, uri: Uri, onCode: (ScannedCode) -> Unit) {
    val image = try {
        InputImage.fromFilePath(context, uri)
    } catch (e: IOException) {
        Log.w(TAG, "Không đọc được ảnh đã chọn", e)
        Toast.makeText(context, R.string.photo_load_failed, Toast.LENGTH_SHORT).show()
        return
    }
    reader.read(
        image = image,
        onResult = { code ->
            if (code != null) {
                onCode(code)
            } else {
                Toast.makeText(context, R.string.photo_no_code, Toast.LENGTH_SHORT).show()
            }
        },
    )
}
