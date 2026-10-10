package com.waka.comic.feature.home.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme

/** Kích thước icon của chỉ báo kéo-để-làm-mới (layout dùng để căn giữa trong khoảng trống). */
val BookRefreshIndicatorSize: Dp = 28.dp

/**
 * Chỉ báo kéo-để-làm-mới kiểu Facebook: icon sách thay cho vòng tròn.
 *  - Đang kéo: icon viền, to dần và rõ dần theo [fraction] (0..1).
 *  - Qua ngưỡng (thả được): icon đặc, màu accent, rung nhẹ một lần.
 *  - Đang tải ([isRefreshing]): icon xám, nhấp nháy.
 * [fraction] là lambda để chỉ đọc ở giai đoạn vẽ, kéo tay không gây recompose.
 * [CẦN CHỐT: icon sách tạm thời, thay bằng logo WAKA dạng vector khi có.]
 */
@Composable
fun BookRefreshIndicator(
    fraction: () -> Float,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val crossed by remember { derivedStateOf { fraction() >= 1f } }
    val armed = crossed && !isRefreshing

    LaunchedEffect(armed) {
        if (armed) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    val transition = rememberInfiniteTransition(label = "refresh_pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 700), RepeatMode.Reverse),
        label = "refresh_pulse_alpha",
    )

    Icon(
        imageVector = if (armed) Icons.Filled.AutoStories else Icons.Outlined.AutoStories,
        contentDescription = null,
        tint = when {
            isRefreshing -> MaterialTheme.colorScheme.onSurfaceVariant
            armed -> WakaHomeAccent
            else -> MaterialTheme.colorScheme.onSurface
        },
        modifier = modifier
            .size(BookRefreshIndicatorSize)
            .graphicsLayer {
                val progress = if (isRefreshing) 1f else fraction().coerceIn(0f, 1f)
                scaleX = 0.5f + 0.5f * progress
                scaleY = scaleX
                alpha = if (isRefreshing) pulse else progress
            },
    )
}

@Preview
@Composable
private fun BookRefreshIndicatorPreview() {
    WakaTheme {
        BookRefreshIndicator(
            fraction = { 1f },
            isRefreshing = true,
        )
    }
}
