package com.waka.comic.feature.reader.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.presentation.chapters.components.SortButton
import com.waka.comic.feature.detail.presentation.chapters.components.chapterTitle

/**
 * Mục lục (Reader 5): `ModalBottomSheet` liệt kê chương, mặc định cũ nhất trước, đổi được thứ tự. Chương đang đọc được
 * tô cam đậm và cuộn tới sẵn. Không làm mờ chương đã đọc (D11).
 * "Đã ra X/Y chương": X là số chương đọc được trong danh sách, Y là [lastChapter] của truyện (không có thì chỉ hiện X).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterDrawer(
    chapters: List<Chapter>,
    currentChapterId: String,
    lastChapter: String?,
    readChapterIds: Set<String>,
    onSelectChapter: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.OLDEST) }
    val sorted = remember(chapters, sortOrder) {
        if (sortOrder == SortOrder.OLDEST) chapters else chapters.asReversed()
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (sorted.indexOfFirst { it.id == currentChapterId } - 2).coerceAtLeast(
            0
        ),
    )

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = WakaHomePanel) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (lastChapter != null) {
                    stringResource(R.string.detail_chapters_count, chapters.size, lastChapter)
                } else {
                    stringResource(R.string.detail_chapters_count_unknown, chapters.size)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            SortButton(
                sortOrder = sortOrder,
                onToggle = {
                    sortOrder =
                        if (sortOrder == SortOrder.OLDEST) SortOrder.LATEST else SortOrder.OLDEST
                },
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        LazyColumn(state = listState, modifier = Modifier.navigationBarsPadding()) {
            items(sorted, key = { it.id }) { chapter ->
                val isCurrent = chapter.id == currentChapterId
                Text(
                    text = chapterTitle(chapter),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        isCurrent -> WakaHomeAccent
                        chapter.id in readChapterIds -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectChapter(chapter.id) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }
    }
}