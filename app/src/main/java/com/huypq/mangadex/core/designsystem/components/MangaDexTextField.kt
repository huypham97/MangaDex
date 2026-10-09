package com.huypq.mangadex.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexShapes
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import com.huypq.mangadex.core.designsystem.MangaDexTypography

/** Fixed height of the field container. */
private val FieldHeight = 44.dp

/** Text style for typed input, colored with the on-background token. */
private val FieldTextStyle: TextStyle = MangaDexTypography.Default.bodyLarge.copy(
    color = MangaDexColors.OnBackground,
)

/**
 * Themed text field with a placeholder and an optional trailing icon.
 *
 * @param value current text.
 * @param onValueChange invoked with the new text on every edit.
 * @param placeholder text shown while [value] is empty.
 * @param modifier optional layout modifier.
 * @param enabled whether the field accepts input.
 * @param singleLine when true, newlines are not allowed.
 * @param visualTransformation transforms the text for display, for example to mask a password.
 * @param keyboardOptions keyboard type and IME options.
 * @param keyboardActions callbacks for the keyboard action buttons.
 * @param trailingIcon optional content drawn at the end of the field.
 */
@Composable
fun MangaDexTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = singleLine,
        textStyle = FieldTextStyle,
        cursorBrush = SolidColor(MangaDexColors.Accent),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = FieldHeight)
                    .clip(MangaDexShapes.Field)
                    .background(MangaDexColors.Surface)
                    .padding(horizontal = MangaDexSpacing.FieldPaddingHorizontal),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = MangaDexSpacing.FieldPaddingVertical),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MangaDexColors.Placeholder,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }
    )
}

@Preview
@Composable
private fun MangaDexTextFieldPreview() {
    MangaDexTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MangaDexTextField(
                value = "",
                onValueChange = {},
                placeholder = "Username or email",
            )
            MangaDexTextField(
                value = "john_doe",
                onValueChange = {},
                placeholder = "Username or email",
            )
            MangaDexTextField(
                value = "secret123",
                onValueChange = {},
                placeholder = "Password",
                trailingIcon = {
                    FieldIcon(
                        icon = Icons.Default.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = MangaDexColors.IconMuted,
                        onClick = {},
                    )
                },
            )
        }
    }
}
