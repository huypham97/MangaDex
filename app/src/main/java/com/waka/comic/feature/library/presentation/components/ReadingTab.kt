package com.waka.comic.feature.library.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.MangaListRow
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.feature.library.presentation.ReadingItemUi
import com.waka.comic.feature.library.presentation.ReadingState
import com.waka.comic.feature.library.presentation.SkeletonRows

/**
 * Tab "Đang đọc" (PBI-25). Dữ liệu từ Room (+ batch API), không phân trang (tối đa 20 truyện).
 * Loading chỉ lúc khởi tạo; rỗng → [EmptyView] (cùng chữ với Library, B-D5 không gọi API).
 */
@Composable
fun ReadingTab(
    state: ReadingState,
    selectionActive: Boolean,
    selectedIds: Set<String>,
    onItemClick: (String) -> Unit,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state is ReadingState.Loading -> Box(modifier) { SkeletonRows() }
        state is ReadingState.Content && state.items.isEmpty() -> EmptyView(
            message = stringResource(R.string.library_empty),
            icon = {
                Icon(
                    Icons.AutoMirrored.Filled.LibraryBooks,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(56.dp),
                )
            },
            modifier = modifier,
        )

        state is ReadingState.Content -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(items = state.items, key = { it.mangaId }) { item ->
                if (selectionActive) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = item.mangaId in selectedIds,
                            onCheckedChange = { onToggle(item.mangaId) },
                            colors = CheckboxDefaults.colors(checkedColor = WakaHomeAccent),
                            modifier = Modifier.padding(start = 8.dp),
                        )
                        ReadingProgressRow(
                            item,
                            onClick = { onItemClick(item.mangaId) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    ReadingProgressRow(item, onClick = { onItemClick(item.mangaId) })
                }
            }
        }
    }
}

@Composable
private fun ReadingProgressRow(
    item: ReadingItemUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = item.totalChapters
    val progress =
        total?.let { stringResource(R.string.library_reading_progress, item.readCount, it) }
    val current = stringResource(
        R.string.library_reading_current, item.currentChapter ?: item.readCount.toString()
    )
    MangaListRow(
        coverUrl = item.coverUrl,
        title = item.title ?: stringResource(R.string.library_reading_title_fallback),
        subtitle = progress,
        meta = current,
        onClick = onClick,
        modifier = modifier,
    )
}