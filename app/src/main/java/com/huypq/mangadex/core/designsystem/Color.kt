package com.huypq.mangadex.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.huypq.mangadex.core.designsystem.MangaDexColors.Surface

/**
 * Core color palette and design tokens for the MangaDex design system.
 */
object MangaDexColors {
    /** Application background color used across screens. */
    val Background = Color(0xFF121212)

    /** Surface color for input fields and flat card components. */
    val Surface = Color(0xFF2C2C30)

    /** Alternative surface color for elements displayed above standard [Surface] cards, such as dialogs. */
    val SurfaceVariant = Color(0xFF1E1E22)

    /** Primary text color used for titles and typed input. */
    val OnBackground = Color(0xFFFFFFFF)

    /** Secondary text color used for subtitles and supporting text. */
    val OnSurfaceVariant = Color(0xFFA5A4A3)

    /** Text color for input placeholders and field labels. */
    val Placeholder = Color(0xFF8A8A8D)

    /** Muted icon color used for secondary or trailing icons, such as password visibility toggles. */
    val IconMuted = Color(0xFF9A9A9A)

    /** Color for textual links and divider labels. */
    val Link = Color(0xFF45BBA4)

    /** Brand color used exclusively for brand marks and logos. */
    val Brand = Color(0xFF09CC9F)

    /** Start color stop for the primary call-to-action (CTA) gradient. */
    val PrimaryGradientStart = Color(0xFF00C29F)

    /** End color stop for the primary call-to-action (CTA) gradient. */
    val PrimaryGradientEnd = Color(0xFF00D6A3)

    /** Text and icon color displayed on enabled primary call-to-action (CTA) buttons. */
    val OnPrimary = Color(0xFFFFFFFF)

    /** Text and icon color displayed on disabled primary call-to-action (CTA) buttons. */
    val DisabledOnPrimary = Color(0x61FFFFFF)

    /** Text and icon color displayed on pressed primary call-to-action (CTA) buttons. */
    val PressedOnPrimary = Color(0xB5FFFFFF)

    /** Color used for form validation errors and inline error messages. */
    val Error = Color(0xFFC83339)

    /** Accent color for enabled or selected states of non-CTA controls. */
    val Accent = Color(0xFF0DCCA0)

    /** Color for divider lines and component outlines, such as [Surface] borders. */
    val Outline = Color(0xFF3A3A3E)

    /** Horizontal gradient used for primary call-to-action (CTA) buttons. */
    val primaryGradient: Brush = Brush.horizontalGradient(
        colors = listOf(PrimaryGradientStart, PrimaryGradientEnd),
    )
}
