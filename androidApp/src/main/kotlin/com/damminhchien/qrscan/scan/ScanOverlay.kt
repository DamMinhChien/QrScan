package com.damminhchien.qrscan.scan

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.damminhchien.qrscan.R
import com.damminhchien.qrscan.ui.Alpha
import com.damminhchien.qrscan.ui.Dimens
import com.damminhchien.qrscan.ui.Palette

private val ViewfinderSize = 280.dp
private val ViewfinderRadius = 32.dp
private val BracketArm = 52.dp
private val BracketStroke = 5.dp
private val LineInset = 14.dp
private val LineStroke = 3.dp
private val GlowStroke = 14.dp
private val BadgeHeight = 36.dp
private val BadgePadding = 14.dp
private val BadgeIcon = 18.dp
private val ControlCircle = 60.dp
private val ControlIcon = 26.dp
private val ControlSpacing = 44.dp
private val BottomPadding = 28.dp
private val HintTop = 36.dp
private val HintGap = 8.dp
private const val SWEEP_MILLIS = 2200
private const val SCRIM_EXTENT = 6000f
private const val CORNER_STEP = 90f
private const val CORNER_COUNT = 4
private const val CORNER_START_ANGLE = 180f

/**
 * Lớp phủ trên camera: huy hiệu "ngoại tuyến", khung ngắm có đường quét chạy, lời nhắc và hai nút
 * (đèn flash, chọn ảnh). Phần ngoài khung được làm tối để mắt dồn vào chỗ cần đưa mã vào.
 */
@Composable
internal fun ScanOverlay(
    hasFlash: Boolean,
    isTorchOn: Boolean,
    cameraUnavailable: Boolean,
    onToggleTorch: () -> Unit,
    onPickPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = Dimens.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(Dimens.GapXLarge))
        OfflineBadge(Modifier.zIndex(1f))
        Spacer(Modifier.weight(1f))
        if (cameraUnavailable) {
            Text(
                text = stringResource(R.string.camera_unavailable),
                color = Palette.OnCamera,
                textAlign = TextAlign.Center,
            )
        } else {
            Viewfinder()
            Hints(Modifier.padding(top = HintTop))
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(ControlSpacing), modifier = Modifier.padding(bottom = BottomPadding)) {
            if (hasFlash) {
                ControlButton(
                    icon = if (isTorchOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                    label = stringResource(R.string.scan_flash),
                    onClick = onToggleTorch,
                )
            }
            ControlButton(Icons.Filled.PhotoLibrary, stringResource(R.string.scan_photo), onPickPhoto)
        }
    }
}

@Composable
private fun OfflineBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(BadgeHeight)
            .background(Palette.OnCamera.copy(alpha = Alpha.GLASS), CircleShape)
            .padding(horizontal = BadgePadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
    ) {
        Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(BadgeIcon), tint = Palette.OnCamera)
        Text(stringResource(R.string.scan_offline_badge), style = MaterialTheme.typography.labelMedium, color = Palette.OnCamera)
    }
}

@Composable
private fun Hints(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(HintGap)) {
        Text(
            text = stringResource(R.string.scan_hint_title),
            style = MaterialTheme.typography.titleLarge,
            color = Palette.OnCamera,
        )
        Text(
            text = stringResource(R.string.scan_hint_body),
            style = MaterialTheme.typography.bodyMedium,
            color = Palette.OnCameraMuted,
            textAlign = TextAlign.Center,
        )
    }
}

/** Khung ngắm: vẽ lớp tối quanh khung, bốn góc bo và đường quét chạy lên xuống. */
@Composable
private fun Viewfinder(modifier: Modifier = Modifier) {
    val sweep = rememberInfiniteTransition(label = "sweep").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SWEEP_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sweepProgress",
    )
    Box(
        modifier = modifier
            .size(ViewfinderSize)
            .drawBehind {
                drawScrim(ViewfinderRadius.toPx())
                drawBrackets(ViewfinderRadius.toPx(), BracketArm.toPx(), BracketStroke.toPx())
                drawSweep(sweep.value, LineInset.toPx(), LineStroke.toPx(), GlowStroke.toPx())
            },
    )
}

private fun DrawScope.drawScrim(radius: Float) {
    val path = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(-SCRIM_EXTENT, -SCRIM_EXTENT, size.width + SCRIM_EXTENT, size.height + SCRIM_EXTENT))
        addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(radius)))
    }
    drawPath(path, Palette.CameraScrim.copy(alpha = Alpha.SCRIM))
}

private fun DrawScope.drawBrackets(radius: Float, arm: Float, stroke: Float) {
    val corner = Path().apply {
        moveTo(0f, arm)
        lineTo(0f, radius)
        arcTo(Rect(0f, 0f, radius * 2, radius * 2), CORNER_START_ANGLE, CORNER_STEP, false)
        lineTo(arm, 0f)
    }
    val center = Offset(size.width / 2, size.height / 2)
    repeat(CORNER_COUNT) { index ->
        rotate(CORNER_STEP * index, center) {
            drawPath(corner, Palette.CameraBracket, style = Stroke(stroke, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawSweep(progress: Float, inset: Float, stroke: Float, glow: Float) {
    val y = inset + (size.height - inset * 2) * progress
    val from = Offset(inset, y)
    val to = Offset(size.width - inset, y)
    drawLine(Palette.CameraLine.copy(alpha = Alpha.GLOW), from, to, glow, StrokeCap.Round)
    drawLine(Palette.CameraLine, from, to, stroke, StrokeCap.Round)
}

@Composable
private fun ControlButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Dimens.GapSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.GapSmall),
    ) {
        Box(
            modifier = Modifier
                .size(ControlCircle)
                .background(Palette.OnCamera.copy(alpha = Alpha.GLASS), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(ControlIcon), tint = Palette.OnCamera)
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = Palette.OnCameraMuted)
    }
}
