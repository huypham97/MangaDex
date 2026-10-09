package com.huypq.mangadex.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexShapes
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme

/**
 * Centered loading spinner that fills the available space.
 *
 * @param modifier optional layout modifier.
 */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = MangaDexColors.Accent,
            strokeWidth = 3.dp,
        )
    }
}

/**
 * Error state with a title, an optional message, and an optional retry action.
 *
 * @param title short summary of the failure.
 * @param message optional details.
 * @param modifier optional layout modifier.
 * @param retryLabel label of the retry button; shown only when [onRetry] is provided.
 * @param onRetry invoked when the user taps retry.
 */
@Composable
fun ErrorView(
    modifier: Modifier = Modifier,
    title: String,
    message: String? = null,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    StatusBlock(
        title = title,
        message = message,
        actionLabel = if (onRetry != null) retryLabel else null,
        onAction = onRetry,
        modifier = modifier,
    )
}

/**
 * Empty state with a title, an optional message, and an optional action.
 *
 * @param title short summary shown to the user.
 * @param message optional details.
 * @param modifier optional layout modifier.
 * @param actionLabel label of the action button; shown only when [onAction] is provided.
 * @param onAction invoked when the user taps the action.
 */
@Composable
fun EmptyView(
    modifier: Modifier = Modifier,
    title: String,
    message: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    StatusBlock(
        title = title,
        message = message,
        actionLabel = actionLabel,
        onAction = onAction,
        modifier = modifier,
    )
}

/**
 * Neutral placeholder box shown while real content is loading.
 *
 * @param modifier sizes and positions the block; must provide a size.
 * @param shape corner shape of the block.
 */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = MangaDexShapes.Field,
) {
    Box(modifier = modifier.background(color = MangaDexColors.Surface, shape = shape))
}

/** Shared layout behind [ErrorView] and [EmptyView]: title, optional message, optional action. */
@Composable
private fun StatusBlock(
    title: String,
    message: String?,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MangaDexSpacing.ScreenHorizontal, vertical = MangaDexSpacing.Xl),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MangaDexColors.OnBackground,
            textAlign = TextAlign.Start,
        )
        if (message != null) {
            Spacer(modifier = Modifier.height(MangaDexSpacing.Sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MangaDexColors.OnSurfaceVariant,
                textAlign = TextAlign.Start,
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(MangaDexSpacing.Lg))
            OutlineButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Preview
@Composable
private fun StatusViewPreview() {
    MangaDexTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ErrorView(
                title = "Something went wrong",
                message = "Failed to load content. Please check your internet connection and try again.",
                retryLabel = "Retry",
                onRetry = {},
            )
            SkeletonBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
            ) {
                LoadingView()
            }
        }
    }
}