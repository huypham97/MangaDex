package com.huypq.mangadex.core.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.DialogProperties
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexShapes

/**
 * Themed confirmation dialog with a confirming and a dismissing action.
 *
 * @param title dialog title.
 * @param message supporting text under the title.
 * @param confirmLabel label of the confirming action.
 * @param dismissLabel label of the dismissing action.
 * @param onConfirm invoked when the user confirms.
 * @param onDismiss invoked when the user dismisses or taps outside the dialog.
 * @param modifier optional layout modifier.
 * @param destructive when true, the confirm action is tinted with the error color.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
        shape = MangaDexShapes.Dialog,
        containerColor = MangaDexColors.SurfaceVariant,
        titleContentColor = MangaDexColors.OnBackground,
        textContentColor = MangaDexColors.OnSurfaceVariant,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (destructive) MangaDexColors.Error else MangaDexColors.Accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = dismissLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MangaDexColors.OnSurfaceVariant,
                )
            }
        }
    )
}