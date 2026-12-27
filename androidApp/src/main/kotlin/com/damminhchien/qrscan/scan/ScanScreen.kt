package com.damminhchien.qrscan.scan

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.damminhchien.qrscan.data.CodeRepository
import com.damminhchien.qrscan.result.ResultScreen
import org.koin.compose.koinInject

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
    }
}
