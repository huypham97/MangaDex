package com.waka.comic.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val WakaColorScheme = darkColorScheme(
    primary = WakaAccent,
    onPrimary = WakaOnAccent,
    background = WakaBackground,
    onBackground = WakaTextPrimary,
    surface = WakaSurface,
    onSurface = WakaTextPrimary,
    surfaceVariant = WakaFieldContainer,
    onSurfaceVariant = WakaTextSecondary,
    outline = WakaTextHint,
    outlineVariant = WakaOutline,
    error = WakaError,
)

/**
 * Theme của app. Dark-first (UI gốc chỉ có nền tối), chưa có light theme.
 * [CẦN CHỐT: font chữ của WAKA – hiện dùng Typography mặc định của Material 3.]
 */
@Composable
fun WakaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WakaColorScheme,
        typography = Typography(),
        content = content,
    )
}
