package com.huypq.mangadex.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.huypq.mangadex.R
import com.huypq.mangadex.core.designsystem.ErrorText
import com.huypq.mangadex.core.designsystem.MangaDexColors
import com.huypq.mangadex.core.designsystem.MangaDexShapes
import com.huypq.mangadex.core.designsystem.MangaDexSpacing
import com.huypq.mangadex.core.designsystem.MangaDexTheme
import com.huypq.mangadex.core.designsystem.asString
import com.huypq.mangadex.core.designsystem.components.ConfirmDialog
import com.huypq.mangadex.core.designsystem.components.ErrorView
import com.huypq.mangadex.core.designsystem.components.MangaDexTopBar
import com.huypq.mangadex.core.designsystem.components.OutlineButton
import com.huypq.mangadex.core.designsystem.components.SkeletonBlock

private val AvatarSize = 72.dp

private val SkeletonNameWidth = 128.dp
private val SkeletonNameHeight = 24.dp

/**
 * Profile tab: shows the signed-in account and offers sign-out.
 *
 * @param uiState state rendered by the screen.
 * @param modifier optional layout modifier.
 * @param onRetry retries the profile request, or `null` to hide the retry action.
 * @param onLogoutRequested opens the sign-out confirmation dialog.
 * @param onLogoutConfirmed signs the user out.
 * @param onLogoutDismissed closes the sign-out dialog without signing out.
 */
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)?,
    onLogoutRequested: () -> Unit,
    onLogoutConfirmed: () -> Unit,
    onLogoutDismissed: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MangaDexColors.Background),
    ) {
        MangaDexTopBar(title = stringResource(R.string.profile_title))

        Column(
            modifier = modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = MangaDexSpacing.ScreenHorizontal),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                when {
                    uiState.username != null -> Account(
                        username = uiState.username,
                        initial = uiState.initial,
                    )

                    uiState.error != null -> ErrorView(
                        title = stringResource(R.string.profile_error_title),
                        message = uiState.error.asString(),
                        retryLabel = stringResource(R.string.action_retry),
                        onRetry = onRetry,
                    )

                    uiState.isLoading -> ProfileSkeleton()
                }
            }

            OutlineButton(
                text = stringResource(R.string.profile_logout),
                onClick = onLogoutRequested,
                isLoading = uiState.isLoading,
                enabled = uiState.isLoggedEnabled,
            )

            Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))
        }
    }

    if (uiState.isLogoutDialogVisible) {
        ConfirmDialog(
            title = stringResource(R.string.logout_dialog_title),
            message = stringResource(R.string.logout_dialog_message),
            confirmLabel = stringResource(R.string.logout_dialog_confirm),
            dismissLabel = stringResource(R.string.action_cancel),
            destructive = true,
            onConfirm = onLogoutConfirmed,
            onDismiss = onLogoutDismissed,
        )
    }
}

/** Avatar showing the username's initial, followed by the username and the account card. */
@Composable
private fun Account(
    username: String,
    initial: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))

        Box(
            modifier = Modifier
                .size(AvatarSize)
                .clip(MangaDexShapes.Pill)
                .background(MangaDexColors.Surface),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                color = MangaDexColors.OnBackground,
            )
        }

        Spacer(modifier = Modifier.height(MangaDexSpacing.Lg))

        Text(
            text = username,
            style = MaterialTheme.typography.titleMedium,
            color = MangaDexColors.OnBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))

        AccountCard(username = username)
    }
}

/** Card that lists the account details. */
@Composable
private fun AccountCard(
    username: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MangaDexShapes.Card,
        color = MangaDexColors.Surface,
    ) {
        Column(modifier = Modifier.padding(MangaDexSpacing.Lg)) {
            Text(
                text = stringResource(R.string.profile_account_section),
                style = MaterialTheme.typography.labelLarge,
                color = MangaDexColors.OnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(MangaDexSpacing.Md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MangaDexSpacing.Lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.profile_username_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MangaDexColors.OnSurfaceVariant,
                )

                Text(
                    text = username,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MangaDexColors.OnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

/** Placeholder shown while the profile is loading. */
@Composable
fun ProfileSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(MangaDexSpacing.Xl))

        SkeletonBlock(
            modifier = Modifier.size(AvatarSize),
            shape = MangaDexShapes.Pill,
        )

        Spacer(modifier = Modifier.height(MangaDexSpacing.Lg))

        SkeletonBlock(
            modifier = Modifier.size(width = SkeletonNameWidth, height = SkeletonNameHeight)
        )
    }
}

@Preview(name = "Profile - loaded", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun ProfileScreenLoadedPreview() {
    MangaDexTheme {
        ProfileScreen(
            uiState = ProfileUiState(username = "waka_reader"),
            onRetry = {},
            onLogoutRequested = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}

@Preview(name = "Profile - error", showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun ProfileScreenErrorPreview() {
    MangaDexTheme {
        ProfileScreen(
            uiState = ProfileUiState(error = ErrorText.Res(R.string.error_network)),
            onRetry = {},
            onLogoutRequested = {},
            onLogoutConfirmed = {},
            onLogoutDismissed = {},
        )
    }
}
