package com.waka.comic.feature.auth.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.feature.auth.domain.model.UserProfile

/** Test tag cho UI test. */
object ProfileTestTags {
    const val Username = "profile_username"
    const val Loading = "profile_loading"
    const val Retry = "profile_retry"
    const val Logout = "profile_logout"
    const val ConfirmLogout = "profile_confirm_logout"
}

/**
 * Màn Cá nhân – UX Proposal (PBI-06, mục 5.2 tài liệu; được phép tự thiết kế vì chưa có UI):
 * avatar chữ cái đầu, username, card "Thông tin tài khoản" (chỉ field có trong API) và nút Đăng xuất.
 * Không hiển thị email/avatar ảnh vì `GET /user/me` không trả về.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onRetry: () -> Unit,
    onLogoutClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(WakaHomeBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .wrapContentHeight(Alignment.CenterVertically),
            )
            Spacer(Modifier.height(24.dp))

            when (val profile = state.profile) {
                UiState.Loading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.testTag(ProfileTestTags.Loading))
                }

                is UiState.Content -> ProfileContent(profile.data)

                is UiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = profile.error.asMessage(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag(ProfileTestTags.Retry)
                    ) {
                        Text(stringResource(R.string.common_retry))
                    }
                }
            }

            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onLogoutClick,
                enabled = !state.isLoggingOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag(ProfileTestTags.Logout),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary
                ),
            ) {
                if (state.isLoggingOut) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        stringResource(R.string.profile_logout),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (state.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissLogoutDialog,
            title = { Text(stringResource(R.string.profile_logout_confirm_title)) },
            text = { Text(stringResource(R.string.profile_logout_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmLogout,
                    enabled = !state.isLoggingOut,
                    modifier = Modifier.testTag(ProfileTestTags.ConfirmLogout),
                ) {
                    Text(stringResource(R.string.profile_logout))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLogoutDialog, enabled = !state.isLoggingOut) {
                    Text(stringResource(R.string.common_cancel))
                }
            },
        )
    }
}

@Composable
private fun ProfileContent(profile: UserProfile) {
    // Avatar placeholder: chữ cái đầu của username (UX Proposal – API không trả ảnh).
    val initial = profile.username.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
    if (initial.isNotEmpty()) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                initial,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(12.dp))
    }
    Text(
        text = profile.username,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag(ProfileTestTags.Username),
    )
    Spacer(Modifier.height(24.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(R.string.profile_account_info),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.profile_username_label),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                profile.username,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}
