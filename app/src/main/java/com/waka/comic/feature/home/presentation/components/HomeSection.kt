package com.waka.comic.feature.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.waka.comic.core.common.UiState
import com.waka.comic.core.designsystem.component.AsyncContent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme

/**
 * Một khối carousel trong panel bo góc: header + nội dung theo [state].
 * Đã tải xong mà rỗng → ẩn cả khối (không có empty state riêng).
 */
@Composable
fun <T> HomeSection(
    state: UiState<List<T>>,
    title: String,
    onShowAll: (() -> Unit)?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (List<T>) -> Unit,
) {
    if (state is UiState.Content && state.data.isEmpty()) return

    Surface(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp),
        shape = RoundedCornerShape(16.dp),
        color = WakaHomePanel,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SectionHeader(
                title = title,
                onShowAll = onShowAll,
                modifier = Modifier.padding(start = 16.dp, end = 4.dp),
            )
            AsyncContent(
                state = state,
                onRetry = onRetry,
                loading = { CarouselSkeleton() },
                content = { items -> content(items) },
            )
        }
    }
}

@Composable
private fun CarouselSkeleton() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(3) { MangaCardSkeleton() }
    }
}

@Preview
@Composable
private fun HomeSectionPreview() {
    WakaTheme {
        HomeSection(
            state = UiState.Content(listOf("Manga 1", "Manga 2", "Manga 3")),
            title = "Truyện Mới Cập Nhật",
            onShowAll = {},
            onRetry = {},
        ) { items ->
            Text(
                text = items.joinToString(", "),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
