package com.huypq.mangadex.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Dark Material 3 color scheme assembled from the [MangaDexColors] tokens. */
private val MangaDexColorscheme = darkColorScheme(
    primary = MangaDexColors.Accent,
    onPrimary = MangaDexColors.OnPrimary,
    primaryContainer = MangaDexColors.PrimaryGradientEnd,
    onPrimaryContainer = MangaDexColors.OnPrimary,

    secondary = MangaDexColors.Link,
    onSecondary = MangaDexColors.OnPrimary,
    secondaryContainer = MangaDexColors.Surface,
    onSecondaryContainer = MangaDexColors.Link,

    background = MangaDexColors.Background,
    onBackground = MangaDexColors.OnBackground,
    surface = MangaDexColors.Surface,
    onSurface = MangaDexColors.OnBackground,
    surfaceVariant = MangaDexColors.SurfaceVariant,
    onSurfaceVariant = MangaDexColors.OnSurfaceVariant,
    surfaceContainer = MangaDexColors.Surface,
    surfaceContainerHigh = MangaDexColors.SurfaceVariant,

    error = MangaDexColors.Error,
    onError = MangaDexColors.OnPrimary,
    errorContainer = MangaDexColors.Error,
    onErrorContainer = MangaDexColors.OnPrimary,

    outline = MangaDexColors.Outline,
    outlineVariant = MangaDexColors.Outline,
    scrim = Color(0xCC000000),
)

/**
 * Core theme provider for the MangaDex design system.
 *
 * @param content The composable content to be styled with the MangaDex theme.
 */
@Composable
fun MangaDexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MangaDexColorscheme,
        typography = MangaDexTypography.Default,
        shapes = MangaDexShapes.materialShapes,
        content = content
    )
}
