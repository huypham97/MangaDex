package com.waka.comic.feature.detail.presentation.chapters.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaBackground
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.Chapter

private const val UnavailableAlpha = 0.4f
private const val TitleSeparator = " · "

/**
 * Một hàng chương. Màu chữ (D5, D9 – chỉ đổi màu): chưa đọc/LoggedOut `onSurface`, đã đọc `onSurfaceVariant`,
 * không khả dụng `onSurface` alpha 0.4 và không bấm được (D10). Có `externalUrl` → badge "Đọc ngoài", bấm mở ngoài (D11).
 * [CẦN CHỐT: màu xám nhạt chính xác của chương đã đọc – ảnh UI chỉ có chương chưa đọc.]
 */
@Composable
fun ChapterRow(
    chapter: Chapter,
    isRead: Boolean,
    onClick: () -> Unit,
    onExternalClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val externalUrl = chapter.externalUrl
    val textColor = when {
        chapter.isUnavailable -> MaterialTheme.colorScheme.onSurface.copy(alpha = UnavailableAlpha)
        isRead -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !chapter.isUnavailable) {
                    if (externalUrl != null) onExternalClick(externalUrl) else onClick()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = chapterTitle(chapter),
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (chapter.isUnavailable) {
                Text(
                    text = stringResource(R.string.detail_chapter_unavailable),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = UnavailableAlpha),
                )
            } else if (externalUrl != null) {
                Text(
                    text = stringResource(R.string.detail_chapter_external),
                    style = MaterialTheme.typography.labelSmall,
                    color = WakaHomeAccent,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

/** D13, D14: "Vol.{v} · Chương {n} · {title}"; không có số chương → "Chương không xác định". */
@Composable
private fun chapterTitle(chapter: Chapter): String {
    val parts = buildList {
        chapter.volume?.let { add(stringResource(R.string.detail_chapter_volume, it)) }
        add(
            chapter.number?.let { stringResource(R.string.detail_chapter_number, it) }
                ?: stringResource(R.string.detail_chapter_unknown),
        )
        chapter.title?.let { add(it) }
    }
    return parts.joinToString(TitleSeparator)
}

@Preview
@Composable
private fun ChapterRowPreviews() {
    WakaTheme {
        Column(Modifier.background(WakaBackground)) {
            ChapterRow(
                chapter = Chapter(
                    id = "1",
                    volume = "1",
                    number = "10",
                    title = "Khởi đầu mới",
                    pages = 20,
                    externalUrl = null,
                    isUnavailable = false,
                ),
                isRead = false,
                onClick = {},
                onExternalClick = {},
            )
            ChapterRow(
                chapter = Chapter(
                    id = "2",
                    volume = "1",
                    number = "9",
                    title = "Chương đã đọc",
                    pages = 22,
                    externalUrl = null,
                    isUnavailable = false,
                ),
                isRead = true,
                onClick = {},
                onExternalClick = {},
            )
            ChapterRow(
                chapter = Chapter(
                    id = "3",
                    volume = null,
                    number = "8",
                    title = "Đọc tại trang ngoài",
                    pages = 0,
                    externalUrl = "https://mangadex.org",
                    isUnavailable = false,
                ),
                isRead = false,
                onClick = {},
                onExternalClick = {},
            )
            ChapterRow(
                chapter = Chapter(
                    id = "4",
                    volume = null,
                    number = "7",
                    title = null,
                    pages = 0,
                    externalUrl = null,
                    isUnavailable = true,
                ),
                isRead = false,
                onClick = {},
                onExternalClick = {},
            )
        }
    }
}
