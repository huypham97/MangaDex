package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaDetailButtonEnd
import com.waka.comic.core.designsystem.theme.WakaDetailButtonStart
import com.waka.comic.core.designsystem.theme.WakaDetailButtonText
import com.waka.comic.core.designsystem.theme.WakaTheme

/** "ĐỌC TỪ ĐẦU" và "ĐỌC MỚI NHẤT": hai nút pill gradient cam bằng nhau. Ở bước này luôn tắt (D11). */
@Composable
fun ActionButtons(
    onReadFirst: () -> Unit,
    onReadLatest: () -> Unit,
    modifier: Modifier = Modifier,
    readFirstEnabled: Boolean = false,
    readLatestEnabled: Boolean = false,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        GradientPillButton(
            stringResource(R.string.detail_read_first),
            onReadFirst,
            readFirstEnabled
        )
        GradientPillButton(
            stringResource(R.string.detail_read_latest),
            onReadLatest,
            readLatestEnabled
        )
    }
}

@Composable
private fun RowScope.GradientPillButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(44.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        WakaDetailButtonStart,
                        WakaDetailButtonEnd
                    )
                )
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = WakaDetailButtonText,
        )
    }
}

@Preview
@Composable
fun ActionButtonsPreview() {
    WakaTheme {
        ActionButtons(
            onReadFirst = {},
            onReadLatest = {},
        )
    }
}
