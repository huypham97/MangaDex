package com.waka.comic.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.common.NumberFormatter
import com.waka.comic.core.designsystem.preview.PreviewSamples
import com.waka.comic.core.designsystem.theme.WakaTextHint
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.MangaListItem
import java.util.Locale

const val MangaGridCardTag = "manga_grid_card"

private val CardShape = RoundedCornerShape(6.dp)

/**
 * Thẻ truyện cho lưới 2 cột (Q8): bìa tỉ lệ 2:3 chiếm hết chiều rộng ô, dưới là tên tối đa 2 dòng, không số liệu.
 * Bìa null → placeholder kèm tên đè lên (như `MangaCard`). [coverUrl] do presentation ghép bằng `ImageUrlBuilder`.
 */
@Composable
fun MangaGridCard(
    item: MangaListItem,
    coverUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .testTag(MangaGridCardTag)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        CoverImage(
            url = coverUrl,
            contentDescription = item.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(CardShape),
        ) {
            if (coverUrl == null) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(8.dp),
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        StatsLine(follows = item.follows, ratingAverage = item.ratingAverage)
    }
}

/** Lượt theo dõi và điểm đánh giá dưới tên (theo ảnh UI). Mục nào thiếu thì ẩn; cả hai thiếu thì không vẽ gì. */
@Composable
private fun StatsLine(follows: Int?, ratingAverage: Double?) {
    if (follows == null && ratingAverage == null) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (follows != null) {
            StatItem(Icons.Outlined.FavoriteBorder, NumberFormatter.formatCompact(follows))
        }
        if (ratingAverage != null) {
            StatItem(Icons.Outlined.StarBorder, String.format(Locale.US, "%.1f", ratingAverage))
        }
    }
}

@Composable
private fun StatItem(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = WakaTextHint, modifier = Modifier.size(16.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = WakaTextHint,
            maxLines = 1,
        )
    }
}

@Preview(widthDp = 180, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MangaGridCardPreview() {
    WakaTheme {
        MangaGridCard(
            item = MangaListItem(
                id = "1",
                title = "Một cái tên truyện rất dài để kiểm tra việc cắt hai dòng gọn gàng"
            ),
            coverUrl = null,
            onClick = {},
        )
    }
}

@Preview(widthDp = 180, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MangaGridCardStatsPreview() {
    WakaTheme {
        MangaGridCard(
            item = PreviewSamples.mangaListItem(),
            coverUrl = null,
            onClick = {},
        )
    }
}

@Preview(widthDp = 180, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MangaGridCardNoStatsPreview() {
    WakaTheme {
        MangaGridCard(
            item = PreviewSamples.mangaListItem(
                title = "Truyện không có số liệu",
                follows = null,
                ratingAverage = null,
            ),
            coverUrl = null,
            onClick = {},
        )
    }
}

@Preview(widthDp = 180, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MangaGridCardOnlyFollowsPreview() {
    WakaTheme {
        MangaGridCard(
            item = PreviewSamples.mangaListItem(
                title = "Chỉ có lượt theo dõi",
                ratingAverage = null,
            ),
            coverUrl = null,
            onClick = {},
        )
    }
}
