package com.damminhchien.qrscan.scan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.damminhchien.qrscan.R

private val ContentPadding = 24.dp
private val SpaceMedium = 12.dp
private val SpaceLarge = 24.dp
private val SpaceSmall = 8.dp
private const val BUTTON_WIDTH_FRACTION = 0.8f

/** Hiện khi chưa có quyền camera: giải thích, nút xin quyền và nút mở Cài đặt (khi bị từ chối vĩnh viễn). */
@Composable
internal fun CameraPermissionPrompt(
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(ContentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.camera_permission_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SpaceMedium))
        Text(
            text = stringResource(R.string.camera_permission_desc),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(SpaceLarge))
        Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth(BUTTON_WIDTH_FRACTION)) {
            Text(stringResource(R.string.grant_permission))
        }
        Spacer(modifier = Modifier.height(SpaceSmall))
        OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth(BUTTON_WIDTH_FRACTION)) {
            Text(stringResource(R.string.open_settings))
        }
    }
}
