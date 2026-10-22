package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaTextHint

const val LabeledPullToRefreshIndicatorTag = "pull_refresh_indicator"

private val DefaultThreshold = 80.dp
private val IndicatorHeight = 24.dp
private const val MaxPullFraction = 1.4f

/**
 * Kéo để làm mới kiểu ảnh UI "Thư viện": nội dung trượt xuống theo ngón tay, khoảng trống phía trên hiện
 * "↓ Kéo xuống để cập nhật" → (quá ngưỡng) "↑ Thả ra để cập nhật" → (đang tải) "spinner Đang tải...". Chữ xám [WakaTextHint].
 * Khi đang làm mới nội dung được giữ ở vị trí ngưỡng để chỉ báo còn thấy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabeledPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = DefaultThreshold,
    content: @Composable () -> Unit,
) {
    val state = rememberPullToRefreshState()
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    val indicatorPx = with(LocalDensity.current) { IndicatorHeight.toPx() }

    // Tỷ lệ ngón tay đã kéo (0.0 là chưa kéo, 1.0 là kéo khít ngưỡng `DefaultThreshold`, tối đa cho phép kéo lố tới `MaxPullFraction` lần)
    // Lamda bỏ qua step Composition/Layout -> Drawing
    val offsetPx = { state.distanceFraction.coerceIn(0f, MaxPullFraction) * thresholdPx }

    Box(
        modifier.pullToRefresh(
            isRefreshing = isRefreshing,
            state = state,
            threshold = threshold,
            onRefresh = onRefresh,
        ),
    ) {
        PullIndicator(
            fraction = { state.distanceFraction },
            isRefreshing = isRefreshing,
            modifier = Modifier
                .align(Alignment.TopCenter)
                // Loading luôn nằm chính giữa khoảng trống mà nội dung vừa trượt xuống chừa ra.
                .graphicsLayer { translationY = (offsetPx() - indicatorPx) / 2f }
        )
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = offsetPx() },
        ) { content() }
    }
}

@Composable
private fun PullIndicator(
    fraction: () -> Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .height(IndicatorHeight)
            .testTag(LabeledPullToRefreshIndicatorTag)
            .graphicsLayer { alpha = if (isRefreshing) 1f else fraction().coerceIn(0f, 1f) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val released = fraction() >= 1f
        when {
            isRefreshing -> CircularProgressIndicator(
                Modifier.size(20.dp),
                color = WakaTextHint,
                strokeWidth = 2.dp,
            )

            else -> Icon(
                imageVector = if (released) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                contentDescription = null,
                tint = WakaTextHint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = stringResource(
                when {
                    isRefreshing -> R.string.pull_refreshing
                    released -> R.string.pull_release
                    else -> R.string.pull_to_refresh
                }
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = WakaTextHint,
        )
    }
}