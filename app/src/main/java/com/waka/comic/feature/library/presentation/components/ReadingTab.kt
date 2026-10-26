package com.waka.comic.feature.library.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.waka.comic.R
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.MangaListRow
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
    onItemClick: (String) -> Unit,
    onDeleteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state is ReadingState.Loading -> ReadingSkeleton(modifier)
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
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            items(items = state.items, key = { it.mangaId }) { item ->
                ReadingProgressRow(
                    item,
                    onClick = { onItemClick(item.mangaId) },
                    onDelete = { onDeleteClick(item.mangaId) },
                )
            }
        }
    }
}

@Composable
fun ReadingSkeleton(modifier: Modifier) {
    Box(modifier) { SkeletonRows() }
}

@Composable
private fun ReadingProgressRow(item: ReadingItemUi, onClick: () -> Unit, onDelete: () -> Unit) {
    val total = item.totalChapters
    val progress = if (total != null) {
        stringResource(R.string.library_reading_progress, item.readCount, total)
    } else {
        stringResource(R.string.library_reading_progress_unknown, item.readCount)
    }
    MangaListRow(
        coverUrl = item.coverUrl,
        title = item.title ?: stringResource(R.string.library_reading_title_fallback),
        subtitle = progress,
        onClick = onClick,
        trailing = {
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = stringResource(R.string.library_reading_delete_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    )
}