package com.waka.comic.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.component.CoverImage
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.home.presentation.model.BannerUi

private val BannerShape = RoundedCornerShape(16.dp)
private const val BannerAspectRatio = 3f / 2f

/**
 * Banner vuốt ngang (tối đa 5), mỗi trang tỉ lệ 3:2, bo góc 16dp, có chấm chỉ báo ở đáy.
 * Chưa tự chuyển trang. [CẦN CHỐT: cách đặt bìa dọc vào khung ngang – hiện crop và phủ gradient để đọc chữ;
 *  hành vi tự chuyển banner.]
 */
@Composable
fun BannerCarousel(
    banners: List<BannerUi>,
    onBannerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPageChange: (Int) -> Unit = {},
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { onPageChange(it) }
    }
    Box(modifier) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 12.dp),
            pageSpacing = 8.dp,
            key = { banners[it].id },
        ) { page ->
            BannerItem(banner = banners[page], onClick = { onBannerClick(banners[page].id) })
        }
        if (banners.size > 1) {
            PagerDots(
                count = banners.size,
                selected = pagerState.currentPage,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
            )
        }
    }
}

@Composable
private fun BannerItem(banner: BannerUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    CoverImage(
        url = banner.coverUrl,
        contentDescription = banner.title,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(BannerAspectRatio)
            .clip(BannerShape)
            .clickable(onClick = onClick),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                        startY = 120f,
                    ),
                ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
        ) {
            Text(
                text = banner.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            banner.author?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PagerDots(count: Int, selected: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(count) { index ->
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (index == selected) WakaHomeAccent else Color.White.copy(alpha = 0.5f)),
            )
        }
    }
}

/** Khung xương banner khi đang tải. */
@Composable
fun BannerSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .aspectRatio(BannerAspectRatio)
            .skeletonPulse()
            .clip(BannerShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Preview
@Composable
private fun BannerCarouselPreview() {
    WakaTheme {
        BannerCarousel(
            banners = listOf(
                BannerUi(
                    id = "1",
                    title = "Chảo Lửa Ngục Kon Tum",
                    author = "Nguyễn Văn A",
                    coverUrl = "https://example.com/cover1.jpg",
                ),
                BannerUi(
                    id = "2",
                    title = "Toàn Trí Độc Giả",
                    author = "Sing Shong",
                    coverUrl = "https://example.com/cover2.jpg",
                ),
            ),
            onBannerClick = {},
        )
    }
}
