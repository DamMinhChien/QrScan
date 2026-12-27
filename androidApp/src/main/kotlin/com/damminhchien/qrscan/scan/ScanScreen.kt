package com.damminhchien.qrscan.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.document.DocumentScanScreen
import com.damminhchien.qrscan.result.ResultScreen
import com.damminhchien.qrscan.ui.Alpha
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.Palette
import org.koin.compose.koinInject

private val DocChipTopOffset = 72.dp
private val DocChipHeight = 36.dp
private val DocChipHorizontalPadding = 14.dp
private val DocChipIconSize = 18.dp

/** Màn quét: kiểm quyền camera, rồi quét; mã mới (không trùng trong 3 giây) được lưu lịch sử và mở màn Kết quả. */
object ScanScreen : Screen {

    @Composable
    override fun Content() {
        val context = LocalContext.current
        val repository: CodeRepository = koinInject()
        val navigator = LocalNavigator.currentOrThrow
        val haptic = LocalHapticFeedback.current

        fun cameraGranted() = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

        var hasCameraPermission by remember { mutableStateOf(cameraGranted()) }
        val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
            hasCameraPermission = it
        }

        // Người dùng có thể cấp quyền trong Cài đặt rồi quay lại app.
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) hasCameraPermission = cameraGranted()
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (hasCameraPermission) {
                ScanCameraContent(
                    onScanResult = { code ->
                        if (repository.addScan(code.raw, code.format, System.currentTimeMillis())) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            navigator.push(ResultScreen(code.raw, code.format))
                        }
                    },
                )
            } else {
                CameraPermissionPrompt(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onOpenSettings = {
                        val uri = Uri.fromParts("package", context.packageName, null)
                        context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri))
                    },
                )
            }
            DocumentPdfChip(
                onCameraOverlay = hasCameraPermission,
                onClick = { navigator.push(DocumentScanScreen()) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = DocChipTopOffset),
            )
        }
    }
}

@Composable
private fun DocumentPdfChip(
    onCameraOverlay: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (onCameraOverlay) {
        Palette.OnCamera.copy(alpha = Alpha.GLASS)
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val contentColor = if (onCameraOverlay) Palette.OnCamera else MaterialTheme.colorScheme.onSecondaryContainer

    Row(
        modifier = modifier
            .height(DocChipHeight)
            .clip(CircleShape)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DocChipHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
    ) {
        Icon(
            imageVector = Icons.Rounded.Description,
            contentDescription = null,
            modifier = Modifier.size(DocChipIconSize),
            tint = contentColor,
        )
        Text(
            text = stringResource(R.string.scan_document_pdf),
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}
