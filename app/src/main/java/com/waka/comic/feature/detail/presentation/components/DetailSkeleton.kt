package com.waka.comic.feature.detail.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaTheme

/** Khung xương khi đang tải thông tin truyện: bìa, tên, hai nút, vài dòng thông tin. */
@Composable
fun DetailSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(
            Modifier
                .statusBarsPadding()
                .height(DetailTopBarHeight + 16.dp)
        )
        SkeletonBox(
            Modifier
                .width(180.dp)
                .aspectRatio(3f / 4f),
            corner = 8.dp,
        )
        Spacer(Modifier.height(16.dp))
        SkeletonBox(
            Modifier
                .width(200.dp)
                .height(24.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SkeletonBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                corner = 22.dp,
            )
            repeat(3) {
                SkeletonBox(
                    Modifier
                        .fillMaxWidth(0.6f)
                        .height(16.dp),
                )
            }
            SkeletonBox(
                Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            )
        }
    }
}

@Composable
private fun SkeletonBox(modifier: Modifier, corner: Dp = 4.dp) {
    Box(
        modifier
            .skeletonPulse()
            .clip(RoundedCornerShape(corner))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

@Preview
@Composable
fun DetailSkeletonPreview() {
    WakaTheme {
        DetailSkeleton(modifier = Modifier.background(WakaHomeBackground))
    }
}