package com.damminhchien.qrscan.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Một màu nhấn theo loại mã: đậm hơn ở nền sáng, nhạt hơn ở nền tối để đủ tương phản. */
internal class Tint(private val light: Color, private val dark: Color) {
    @Composable
    fun current(): Color = if (isSystemInDarkTheme()) dark else light
}

/** Toàn bộ màu và độ trong suốt dùng trong app; không viết màu trần ở nơi khác. */
internal object Palette {
    val Accent = Color(0xFF2457F5)
    val AccentDeep = Color(0xFF14349E)
    val AccentSoft = Color(0xFFE8EEFF)
    val AccentOnDark = Color(0xFF8FB0FF)
    val AccentContainerDark = Color(0xFF1B2F6E)
    val AccentOnContainerDark = Color(0xFFDCE6FF)

    val Ground = Color(0xFFF5F7FB)
    val Ink = Color(0xFF0E1726)
    val Muted = Color(0xFF5B6577)
    val Line = Color(0xFFE3E8F1)
    val Outline = Color(0xFFD3DBEA)
    val Chip = Color(0xFFE6EBF4)

    val GroundDark = Color(0xFF0B1322)
    val CardDark = Color(0xFF141E33)
    val BarDark = Color(0xFF101A2E)
    val InkDark = Color(0xFFE6EBF5)
    val MutedDark = Color(0xFFA7B3C9)
    val LineDark = Color(0xFF253049)
    val OutlineDark = Color(0xFF3A4866)
    val ChipDark = Color(0xFF1D2740)

    val Blue = Tint(Color(0xFF2457F5), Color(0xFF8FB0FF))
    val Green = Tint(Color(0xFF0B7A4B), Color(0xFF6FD6A3))
    val Teal = Tint(Color(0xFF0B6B5E), Color(0xFF6FD5C6))
    val Slate = Tint(Color(0xFF44506A), Color(0xFFB4BED3))
    val Violet = Tint(Color(0xFF5B3FD1), Color(0xFFB7A6FF))
    val Orange = Tint(Color(0xFF9A4A00), Color(0xFFFFB878))

    val OnCamera = Color(0xFFFFFFFF)
    val OnCameraMuted = Color(0xFFC3CDE0)
    val CameraBracket = Color(0xFF8FB0FF)
    val CameraLine = Color(0xFF9DB8FF)
    val CameraScrim = Color(0xFF050A16)
    val CameraBackdrop = Color(0xFF0B1322)
}

internal object Alpha {
    const val TINT = 0.12f
    const val SCRIM = 0.64f
    const val GLASS = 0.14f
    const val GLOW = 0.35f
}
