package com.huypq.mangadex.core.designsystem.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexTheme

/** Size of the icon glyph drawn inside the touch target. */
private val FieldIconGlyphSize = 20.dp

/** Width of the tappable area around the glyph. */
private val FieldIconTouchWidth = 48.dp

/** Height of the tappable area around the glyph. */
private val FieldIconTouchHeight = 44.dp

/**
 * Small tappable icon used inside text fields, such as the password visibility toggle.
 *
 * @param icon glyph to draw.
 * @param contentDescription accessibility label, also used as the click label.
 * @param tint color applied to the glyph.
 * @param onClick invoked when the icon is tapped.
 * @param modifier optional layout modifier.
 */
@Composable
fun FieldIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(width = FieldIconTouchWidth, height = FieldIconTouchHeight)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(FieldIconGlyphSize),
        )
    }
}

@Preview
@Composable
private fun FieldIconPreview() {
    MangaDexTheme {
        FieldIcon(
            icon = Icons.Default.Search,
            contentDescription = "Search",
            tint = MangaDexColors.IconMuted,
            onClick = {},
        )
    }
}