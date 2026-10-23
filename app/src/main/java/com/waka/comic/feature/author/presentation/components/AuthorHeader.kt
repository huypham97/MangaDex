package com.waka.comic.feature.author.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.component.AvatarPlaceholder
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.author.domain.model.AuthorProfile

object AuthorTestTags {
    const val Header = "author_header"
    const val HeaderSkeleton = "author_header_skeleton"
    const val Close = "author_close"
    const val Name = "author_name"
}

private val AvatarSize = 80.dp

/**
 * Header: avatar tròn lớn + tên (ellipsis 2 dòng) + nút X ở góc phải (theo ảnh Waka VH 19).
 * // [CẦN CHỐT Q25] Không Share. // [CẦN CHỐT Q26] Không "yêu thích", không "Tác giả khác".
 * Chữ dùng `onSurface` của theme chính (Q29 đã chốt).
 */
@Composable
fun AuthorHeader(profile: AuthorProfile, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(AuthorTestTags.Header)
            .padding(start = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AvatarPlaceholder(
            imageUrl = profile.imageUrl,
            contentDescription = stringResource(R.string.author_avatar_cd, profile.name),
            size = AvatarSize,
        )
        Text(
            text = profile.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .testTag(AuthorTestTags.Name),
        )
        CloseButton(onClose)
    }
}

@Composable
fun AuthorHeaderSkeleton(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag(AuthorTestTags.HeaderSkeleton)
            .padding(start = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier
                .size(AvatarSize)
                .skeletonPulse()
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Column(Modifier.weight(1f)) {
            Box(
                Modifier
                    .fillMaxWidth(0.6f)
                    .height(20.dp)
                    .skeletonPulse()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
        CloseButton(onClose)
    }
}

@Composable
fun AuthorHeaderError(
    message: String,
    onRetry: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ErrorBlock(message = message, onRetry = onRetry, modifier = Modifier.weight(1f))
        CloseButton(onClose)
    }
}

@Composable
fun CloseButton(onClose: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClose, modifier = modifier.testTag(AuthorTestTags.Close)) {
        Icon(
            Icons.Filled.Close,
            contentDescription = stringResource(R.string.author_close_cd),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 300)
@Composable
private fun AuthorHeaderWithBioPreview() {
    WakaTheme {
        AuthorHeader(
            profile = AuthorProfile(
                id = "author-1",
                name = "Tác giả Mẫu",
                imageUrl = null,
                biography = "Tiểu sử tác giả mẫu dùng cho preview.",
            ),
            onClose = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 260)
@Composable
private fun AuthorHeaderSkeletonPreview() {
    WakaTheme { AuthorHeaderSkeleton(onClose = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 300)
@Composable
private fun AuthorHeaderErrorPreview() {
    WakaTheme {
        AuthorHeaderError(
            message = "Không thể tải hồ sơ tác giả",
            onRetry = {},
            onClose = {})
    }
}
