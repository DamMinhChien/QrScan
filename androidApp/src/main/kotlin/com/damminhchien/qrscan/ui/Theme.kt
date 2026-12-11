package com.damminhchien.qrscan.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Palette.AccentSoft,
    onPrimaryContainer = Palette.AccentDeep,
    secondaryContainer = Palette.AccentSoft,
    onSecondaryContainer = Palette.Accent,
    background = Palette.Ground,
    onBackground = Palette.Ink,
    surface = Palette.Ground,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.Chip,
    onSurfaceVariant = Palette.Muted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    outline = Palette.Outline,
    outlineVariant = Palette.Line,
)

private val DarkColors = darkColorScheme(
    primary = Palette.AccentOnDark,
    onPrimary = Palette.Ink,
    primaryContainer = Palette.AccentContainerDark,
    onPrimaryContainer = Palette.AccentOnContainerDark,
    secondaryContainer = Palette.AccentContainerDark,
    onSecondaryContainer = Palette.AccentOnDark,
    background = Palette.GroundDark,
    onBackground = Palette.InkDark,
    surface = Palette.GroundDark,
    onSurface = Palette.InkDark,
    surfaceVariant = Palette.ChipDark,
    onSurfaceVariant = Palette.MutedDark,
    surfaceContainerLowest = Palette.CardDark,
    surfaceContainerLow = Palette.CardDark,
    surfaceContainer = Palette.BarDark,
    outline = Palette.OutlineDark,
    outlineVariant = Palette.LineDark,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

private val Base = Typography()
private val AppTypography = Base.copy(
    headlineMedium = Base.headlineMedium.copy(
        fontSize = Dimens.TitleSize,
        fontWeight = FontWeight.Bold,
        letterSpacing = Dimens.TitleTracking,
    ),
    titleLarge = Base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = Base.labelMedium.copy(fontWeight = FontWeight.SemiBold),
)

/** Theme của app: một màu nhấn xanh, nền xám nhạt, thẻ trắng bo góc lớn; tự chuyển sáng/tối theo hệ thống. */
@Composable
fun QrScanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
