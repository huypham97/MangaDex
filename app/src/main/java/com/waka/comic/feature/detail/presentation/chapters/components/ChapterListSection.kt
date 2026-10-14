package com.waka.comic.feature.detail.presentation.chapters.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.waka.comic.R
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.paging.PagingFooter
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.presentation.chapters.ChapterListUiState
import com.waka.comic.feature.detail.presentation.chapters.ReadMarkerState
import kotlinx.coroutines.flow.flowOf

fun LazyListScope.chapterListSection(
    chapters: LazyPagingItems<Chapter>,
    uiState: ChapterListUiState,
    lastChapter: String?,
    onSortToggle: () -> Unit,
    onChapterClick: (Chapter) -> Unit,
    onExternalClick: (String) -> Unit,
) {
    item(key = "chapters_header") {
        PanelRow {
            ChapterHeader(
                total = uiState.totalChapters,
                lastChapter = lastChapter,
                sortOrder = uiState.sortOrder,
                onSortToggle = onSortToggle,
            )
        }
    }

    when (val refresh = chapters.loadState.refresh) {
        LoadState.Loading -> item(key = "chapters_loading") { PanelRow { ChapterSkeletonRows() } }
        is LoadState.Error -> item(key = "chapters_error") {
            PanelRow {
                ErrorBlock(
                    ErrorMapper.map(refresh.error).asMessage(),
                    onRetry = { chapters.retry() },
                )
            }
        }

        is LoadState.NotLoading -> {
            if (chapters.itemCount == 0) {
                item(key = "chapters_empty") {
                    PanelRow {
                        Text(
                            text = stringResource(R.string.detail_chapters_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(count = chapters.itemCount, key = chapters.itemKey { it.id }) { index ->
                    chapters[index]?.let { chapter ->
                        val isRead =
                            (uiState.readMarkerState as? ReadMarkerState.Success)
                                ?.readChapterIds?.contains(chapter.id) == true
                        PanelRow {
                            ChapterRow(
                                chapter = chapter,
                                isRead = isRead,
                                onClick = { onChapterClick(chapter) },
                                onExternalClick = onExternalClick,
                            )
                        }
                    }
                }
                item(key = "chapters_footer") {
                    PanelRow {
                        PagingFooter(
                            loadState = chapters.loadState.append,
                            onRetry = { chapters.retry() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelRow(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(WakaHomePanel)
    ) { content() }
}

@Composable
private fun ChapterHeader(
    total: Int?,
    lastChapter: String?,
    sortOrder: SortOrder,
    onSortToggle: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.detail_tab_chapters),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = WakaHomeAccent,
            )
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth(0.2f)
                    .height(2.dp)
                    .background(WakaHomeAccent)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (total != null) {
                Text(
                    text = if (lastChapter != null) {
                        stringResource(R.string.detail_chapters_count, total, lastChapter)
                    } else {
                        stringResource(R.string.detail_chapters_count_unknown, total)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            } else {
                Box(
                    Modifier
                        .height(16.dp)
                        .fillMaxWidth(0.3f)
                )
            }
            SortButton(sortOrder = sortOrder, onToggle = onSortToggle)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Composable
private fun ChapterSkeletonRows() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        repeat(4) {
            Box(
                Modifier
                    .fillMaxWidth(if (it % 2 == 0) 0.9f else 0.7f)
                    .height(16.dp)
                    .skeletonPulse()
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}

@Preview
@Composable
private fun ChapterListSectionContentPreview() {
    val sampleChapters = listOf(
        Chapter(
            id = "1",
            volume = "1",
            number = "10",
            title = "Chương mới nhất",
            pages = 20,
            externalUrl = null,
            isUnavailable = false,
        ),
        Chapter(
            id = "2",
            volume = "1",
            number = "9",
            title = "Chương đã đọc",
            pages = 22,
            externalUrl = null,
            isUnavailable = false,
        ),
        Chapter(
            id = "3",
            volume = null,
            number = "8",
            title = "Đọc tại trang ngoài",
            pages = 0,
            externalUrl = "https://mangadex.org",
            isUnavailable = false,
        ),
        Chapter(
            id = "4",
            volume = null,
            number = "7",
            title = null,
            pages = 0,
            externalUrl = null,
            isUnavailable = true,
        ),
    )
    val chaptersFlow = flowOf(PagingData.from(sampleChapters))
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        LazyColumn {
            chapterListSection(
                chapters = chapters,
                uiState = ChapterListUiState(
                    sortOrder = SortOrder.LATEST,
                    readMarkerState = ReadMarkerState.Success(setOf("2")),
                    totalChapters = 10,
                ),
                lastChapter = "10",
                onSortToggle = {},
                onChapterClick = {},
                onExternalClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun ChapterListSectionLoadingPreview() {
    val chaptersFlow = flowOf(
        PagingData.empty<Chapter>(
            sourceLoadStates = LoadStates(
                refresh = LoadState.Loading,
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true),
            ),
        ),
    )
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        LazyColumn {
            chapterListSection(
                chapters = chapters,
                uiState = ChapterListUiState(
                    sortOrder = SortOrder.LATEST,
                    totalChapters = null,
                ),
                lastChapter = null,
                onSortToggle = {},
                onChapterClick = {},
                onExternalClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun ChapterListSectionErrorPreview() {
    val chaptersFlow = flowOf(
        PagingData.empty<Chapter>(
            sourceLoadStates = LoadStates(
                refresh = LoadState.Error(RuntimeException("Không thể tải danh sách chương")),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true),
            ),
        ),
    )
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        LazyColumn {
            chapterListSection(
                chapters = chapters,
                uiState = ChapterListUiState(
                    sortOrder = SortOrder.LATEST,
                    totalChapters = null,
                ),
                lastChapter = null,
                onSortToggle = {},
                onChapterClick = {},
                onExternalClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun ChapterListSectionEmptyPreview() {
    val chaptersFlow = flowOf(
        PagingData.empty<Chapter>(
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = true),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true),
            ),
        ),
    )
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        LazyColumn {
            chapterListSection(
                chapters = chapters,
                uiState = ChapterListUiState(
                    sortOrder = SortOrder.LATEST,
                    totalChapters = 0,
                ),
                lastChapter = null,
                onSortToggle = {},
                onChapterClick = {},
                onExternalClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun ChapterListSectionFooterErrorPreview() {
    val sampleChapters = listOf(
        Chapter(
            id = "1",
            volume = "1",
            number = "10",
            title = "Chương 10",
            pages = 20,
            externalUrl = null,
            isUnavailable = false,
        ),
    )
    val chaptersFlow = flowOf(
        PagingData.from(
            data = sampleChapters,
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = false),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.Error(RuntimeException("Lỗi tải thêm")),
            ),
        ),
    )
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        LazyColumn {
            chapterListSection(
                chapters = chapters,
                uiState = ChapterListUiState(
                    sortOrder = SortOrder.OLDEST,
                    totalChapters = 50,
                ),
                lastChapter = null,
                onSortToggle = {},
                onChapterClick = {},
                onExternalClick = {},
            )
        }
    }
}
