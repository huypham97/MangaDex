package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.feature.detail.presentation.FollowUiState

const val FollowButtonTag = "follow_button"

/**
 * Nút ♥ ở thanh trên. Updating hiện ngay icon đích (optimistic) với alpha thấp và khóa tap; Checking hiện spinner nhỏ.
 * [FollowUiState.Unavailable] không vẽ gì (màn quyết định việc ẩn khi `mangaState` lỗi, B16-15).
 */
@Composable
fun FollowButton(
    state: FollowUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state == FollowUiState.Unavailable) return
    val filled = state == FollowUiState.Following || state == FollowUiState.Updating(true)
    val busy = state == FollowUiState.Checking || state is FollowUiState.Updating
    IconButton(
        onClick = onClick,
        enabled = !busy,
        modifier = modifier.testTag(FollowButtonTag)
    ) {
        if (state == FollowUiState.Checking) {
            CircularProgressIndicator(
                Modifier.size(20.dp),
                color = WakaHomeAccent,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(if (filled) R.string.follow_cd_unfollow else R.string.follow_cd_follow),
                tint = if (filled) WakaHomeAccent else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.alpha(if (busy) 0.6f else 1f),
            )
        }
    }
}
