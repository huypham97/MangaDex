package com.huypq.mangadex.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape tokens and Material shape mappings for the MangaDex design system.
 */
object MangaDexShapes {

    /** Corner shape used for input fields and search bars. */
    val Field = RoundedCornerShape(8.dp)

    /** Pill-shaped rounding used for primary call-to-action buttons. */
    val Pill = CircleShape

    /** Corner shape used for cards, list items, and surface containers. */
    val Card = RoundedCornerShape(12.dp)

    /** Corner shape used for dialogs and bottom sheets. */
    val Dialog = RoundedCornerShape(16.dp)

    /** Corner shape used for small chips and tags. */
    val Chip = RoundedCornerShape(6.dp)

    /** Default Material 3 shape scheme mapping custom shape tokens to component slots. */
    val materialShapes = Shapes(
        extraSmall = Chip,
        small = Field,
        medium = Card,
        large = Dialog,
        extraLarge = Dialog,
    )
}
