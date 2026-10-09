package com.huypq.mangadex.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography scale and text styles for the MangaDex design system.
 */
object MangaDexTypography {

    /** Default typography styles mapped to Material 3 Typography. */
    val Default: Typography = Typography().let { base ->
        base.copy(
            // App bar title, dialog titles.
            titleLarge = base.titleLarge.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
            titleMedium = base.titleMedium.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            // Input text, the value the reader typed. Measured 16 sp.
            bodyLarge = base.bodyLarge.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            bodyMedium = base.bodyMedium.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            // Form errors and the Login subtitle. Measured ~13 sp.
            bodySmall = base.bodySmall.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
            // Primary CTA label. Measured 14 sp with ~1 sp of tracking.
            labelLarge = base.labelLarge.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 1.sp,
            ),
            labelMedium = base.labelMedium.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
            ),
            labelSmall = base.labelSmall.copy(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                letterSpacing = 0.5.sp,
            ),
        )
    }

    /** Text style used for input field text and placeholder content. */
    val fieldTextStyle: TextStyle = Default.bodyLarge
}
