package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.common.NumberFormatter
import com.waka.comic.core.common.UiState
import com.waka.comic.core.designsystem.component.AsyncContent
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.detail.domain.model.MangaStats
import java.util.Locale

/**
 * "Theo dõi" (thay Lượt thích) và "Đánh giá" (thay Lượt đọc), cùng kiểu dòng với các dòng thông tin khác.
 * Khối tự tải/lỗi riêng (D7); chưa có điểm đánh giá thì ẩn dòng "Đánh giá" (D9).
 */
@Composable
fun StatsRow(
    state: UiState<MangaStats>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AsyncContent(
        state = state,
        onRetry = onRetry,
        modifier = modifier,
        loading = { StatsSkeleton(modifier) },
    ) { stats ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoRow(
                icon = Icons.Outlined.BookmarkBorder,
                label = stringResource(R.string.detail_follows),
                value = NumberFormatter.formatCompact(stats.follows),
            )
            stats.ratingAverage?.let { average ->
                InfoRow(
                    icon = Icons.Outlined.StarBorder,
                    label = stringResource(R.string.detail_rating),
                    value = String.format(Locale.US, "%.1f", average),
                )
            }
        }
    }
}

@Composable
private fun StatsSkeleton(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(2) {
            Box(
                Modifier
                    .fillMaxWidth(0.5f)
                    .height(16.dp)
                    .skeletonPulse()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Preview(name = "Success State", showBackground = true)
@Composable
private fun StatsRowSuccessPreview() {
    WakaTheme {
        val mockStats = MangaStats(
            follows = 12500,
            ratingAverage = 8.7,
        )

        StatsRow(
            state = UiState.Content(mockStats),
            onRetry = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun StatsRowLoadingPreview() {
    WakaTheme {
        StatsRow(
            state = UiState.Loading,
            onRetry = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
