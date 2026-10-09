package com.huypq.mangadex.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexShapes
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme

/** Fixed height of [PrimaryButton]. */
private val ButtonHeight = 44.dp

/** Diameter of the loading spinner shown while [PrimaryButton]/[OutlineButton] is busy. */
private val ButtonSpinnerSize = 20.dp

/**
 * Filled call-to-action button painted with the brand gradient.
 *
 * @param text label shown on the button.
 * @param onClick invoked when the button is tapped.
 * @param modifier optional layout modifier.
 * @param enabled whether the button can be tapped.
 * @param isLoading when true, replaces the label with a spinner and blocks taps.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    MangaDexButtonBase(
        onClick = onClick,
        enabled = enabled,
        isLoading = isLoading,
        progressColor = MangaDexColors.OnPrimary,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .clip(MangaDexShapes.Pill)
            .background(MangaDexColors.primaryGradient),
    ) { isPressed ->
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = when {
                !enabled -> MangaDexColors.DisabledOnPrimary
                isPressed -> MangaDexColors.PressedOnPrimary
                else -> MangaDexColors.OnPrimary
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/**
 * Secondary button with an outline and a colored label.
 *
 * @param text label shown on the button.
 * @param onClick invoked when the button is tapped.
 * @param modifier optional layout modifier.
 * @param enabled whether the button can be tapped.
 * @param isLoading when true, replaces the label with a spinner and blocks taps.
 * @param contentColor color of the label and the spinner.
 */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentColor: Color = MangaDexColors.Link,
) {
    MangaDexButtonBase(
        onClick = onClick,
        enabled = enabled,
        isLoading = isLoading,
        progressColor = contentColor,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ButtonHeight)
            .clip(MangaDexShapes.Pill)
            .border(width = 1.dp, color = MangaDexColors.Outline, shape = MangaDexShapes.Pill)
            .padding(horizontal = MangaDexSpacing.Lg, vertical = MangaDexSpacing.Md),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) contentColor else MangaDexColors.DisabledOnPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/**
 * Shared button shell: handles the pressed state and swaps [label] for a spinner while loading.
 */
@Composable
private fun MangaDexButtonBase(
    onClick: () -> Unit,
    enabled: Boolean,
    isLoading: Boolean,
    progressColor: Color,
    modifier: Modifier = Modifier,
    label: @Composable (isPressed: Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled && !isLoading,
            role = Role.Button,
            onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(ButtonSpinnerSize),
                color = progressColor,
                strokeWidth = 2.dp,
            )
        } else {
            label(isPressed)
        }
    }
}

@Preview
@Composable
private fun PrimaryButtonPreview() {
    MangaDexTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PrimaryButton(
                text = "Primary Button",
                onClick = {},
            )
            PrimaryButton(
                text = "Disabled Button",
                onClick = {},
                enabled = false,
            )
            PrimaryButton(
                text = "Loading Button",
                onClick = {},
                isLoading = true,
            )
            OutlineButton(
                text = "Outline Button",
                onClick = {},
            )
        }
    }
}