package com.waka.comic.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.designsystem.component.CoverImage
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.feature.home.presentation.model.MangaCardUi

private val CardWidth = 132.dp
private val CardHeight = 192.dp
private val CardShape = RoundedCornerShape(8.dp)

/** Hàng cuộn ngang các thẻ truyện (bìa dọc ≈ 2:3, cách nhau 12dp, thẻ cuối bị cắt để gợi ý cuộn). */
@Composable
fun MangaCarousel(
    items: List<MangaCardUi>,
    onMangaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items, key = { it.id }) { manga ->
            MangaCard(manga = manga, onClick = { onMangaClick(manga.id) })
        }
    }
}

/**
 * Thẻ truyện chỉ có bìa (đúng ảnh UI, không có chữ dưới bìa). Khi chưa có ảnh, tên truyện hiện đè
 * lên placeholder. [CẦN CHỐT: có hiện tên dưới bìa không – ảnh UI không có.]
 */
@Composable
fun MangaCard(
    manga: MangaCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CoverImage(
        url = manga.coverUrl,
        contentDescription = manga.title,
        modifier = modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .clickable(onClick = onClick),
    ) {
        if (manga.coverUrl == null) {
            Text(
                text = manga.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center).padding(8.dp),
            )
        }
    }
}

/** Thẻ khung xương khi đang tải. */
@Composable
fun MangaCardSkeleton(modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(CardWidth)
            .height(CardHeight)
            .skeletonPulse()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Preview
@Composable
private fun MangaCarouselPreview() {
    WakaTheme {
        MangaCarousel(
            items = listOf(
                MangaCardUi(id = "1", title = "Manga 1", coverUrl = "https://example.com/cover1.jpg"),
                MangaCardUi(id = "2", title = "Manga 2", coverUrl = null),
                MangaCardUi(id = "3", title = "Manga 3", coverUrl = "https://example.com/cover3.jpg"),
            ),
            onMangaClick = {},
        )
    }
}
