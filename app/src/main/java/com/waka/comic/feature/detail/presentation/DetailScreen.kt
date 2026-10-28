package com.waka.comic.feature.detail.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.waka.comic.R
import com.waka.comic.core.common.UiState
import com.waka.comic.core.designsystem.component.AsyncContent
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.Chapter
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.feature.detail.domain.model.MangaStats
import com.waka.comic.feature.detail.domain.model.SortOrder
import com.waka.comic.feature.detail.presentation.chapters.ChapterListUiState
import com.waka.comic.feature.detail.presentation.chapters.ReadMarkerState
import com.waka.comic.feature.detail.presentation.chapters.components.chapterListSection
import com.waka.comic.feature.detail.presentation.components.ActionButtons
import com.waka.comic.feature.detail.presentation.components.AuthorInfoRow
import com.waka.comic.feature.detail.presentation.components.DetailHeader
import com.waka.comic.feature.detail.presentation.components.DetailSkeleton
import com.waka.comic.feature.detail.presentation.components.DetailTopBar
import com.waka.comic.feature.detail.presentation.components.DetailTopBarHeight
import com.waka.comic.feature.detail.presentation.components.ExpandableDescription
import com.waka.comic.feature.detail.presentation.components.FollowButton
import com.waka.comic.feature.detail.presentation.components.InfoRow
import com.waka.comic.feature.detail.presentation.components.StatsRow
import com.waka.comic.feature.detail.presentation.components.TagRow
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi
import kotlinx.coroutines.flow.flowOf

/** Cuộn quá khoảng này thì thanh trên đạt độ đậm tối đa. */
private val TopBarFadeDistance = 240.dp
private val PanelShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

/**
 * Màn Chi tiết full-screen: `Scaffold` riêng, KHÔNG có BottomBar (D12, D13). Thanh trên là lớp nổi phủ lên nội dung
 * nên `Scaffold` không dùng `topBar`; inset được tự xử lý để nền bìa tràn lên dưới status bar.
 */
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    onBack: () -> Unit,
    onReadFirstChapter: () -> Unit,
    onReadLatestChapter: () -> Unit,
    readFirstEnabled: Boolean,
    readLatestEnabled: Boolean,
    onRetryManga: () -> Unit,
    onRetryStats: () -> Unit,
    chaptersState: ChapterListUiState,
    chapters: LazyPagingItems<Chapter>,
    onChapterClick: (Chapter) -> Unit,
    onExternalClick: (String) -> Unit,
    onSortToggle: () -> Unit,
    onFollowClick: () -> Unit,
    onAuthorClick: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val fadePx = with(LocalDensity.current) { TopBarFadeDistance.toPx() }
    val topBarProgress by remember(listState, fadePx) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / fadePx).coerceIn(0f, 1f)
        }
    }
    val title = (uiState.mangaState as? UiState.Content)?.data?.title.orEmpty()

    Scaffold(
        modifier = modifier,
        containerColor = WakaHomeBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.navigationBarsPadding()) },
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = WindowInsets.navigationBars.asPaddingValues(),
            ) {
                item(key = "manga") {
                    AsyncContent(
                        state = uiState.mangaState,
                        onRetry = onRetryManga,
                        modifier = Modifier.padding(top = DetailTopBarHeightWithInset()),
                        loading = { DetailSkeleton() },
                    ) { manga ->
                        MangaContent(
                            manga = manga,
                            uiState = uiState,
                            onReadFirstChapter = onReadFirstChapter,
                            onReadLatestChapter = onReadLatestChapter,
                            readFirstEnabled = readFirstEnabled,
                            readLatestEnabled = readLatestEnabled,
                            onRetryStats = onRetryStats,
                            onAuthorClick = onAuthorClick,
                        )
                    }
                }
                // Chỉ hiện danh sách chương khi đã có thông tin truyện (tránh nháy khi truyện lỗi/đang tải).
                if (uiState.mangaState is UiState.Content) {
                    chapterListSection(
                        chapters = chapters,
                        uiState = chaptersState,
                        lastChapter = uiState.mangaState.data.lastChapter,
                        onSortToggle = onSortToggle,
                        onChapterClick = onChapterClick,
                        onExternalClick = onExternalClick,
                    )
                }
            }
            DetailTopBar(
                title = title,
                progress = { topBarProgress },
                onBack = onBack,
                modifier = Modifier.align(Alignment.TopCenter),
                actions = {
                    if (uiState.mangaState is UiState.Content) {
                        FollowButton(state = uiState.follow, onClick = onFollowClick)
                    }
                }
            )
        }
    }
}

/** Khối lỗi nằm dưới thanh trên (khối lỗi không có header chừa chỗ sẵn). */
@Composable
private fun DetailTopBarHeightWithInset() =
    DetailTopBarHeight + WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

@Composable
fun MangaContent(
    manga: MangaDetailUi,
    uiState: DetailUiState,
    onReadFirstChapter: () -> Unit,
    onReadLatestChapter: () -> Unit,
    readFirstEnabled: Boolean,
    readLatestEnabled: Boolean,
    onRetryStats: () -> Unit,
    onAuthorClick: (String) -> Unit,
) {
    Column {
        DetailHeader(manga = manga)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PanelShape)
                .background(WakaHomePanel),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ActionButtons(
                    onReadFirst = onReadFirstChapter,
                    onReadLatest = onReadLatestChapter,
                    readFirstEnabled = readFirstEnabled,
                    readLatestEnabled = readLatestEnabled,
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (manga.authors.isNotEmpty()) {
                        AuthorInfoRow(authors = manga.authors, onAuthorClick = onAuthorClick)
                    }
                    manga.status?.let { status ->
                        InfoRow(
                            icon = Icons.Outlined.Info,
                            label = stringResource(R.string.detail_status),
                            value = status.toDisplayText(),
                        )
                    }
                    StatsRow(state = uiState.statsState, onRetry = onRetryStats)
                }
                TagRow(tags = manga.tags)
            }
            if (!manga.description.isNullOrBlank()) {
                SectionDivider()
                ExpandableDescription(
                    description = manga.description,
                    modifier = Modifier.padding(16.dp),
                )
            }
            SectionDivider()
        }
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(thickness = 6.dp, color = WakaHomeBackground)
}

@Preview
@Composable
fun DetailScreenPreview() {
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
        Chapter(
            id = "2",
            volume = "1",
            number = "9",
            title = "Chương 9",
            pages = 22,
            externalUrl = null,
            isUnavailable = false,
        ),
    )
    val chaptersFlow = flowOf(PagingData.from(sampleChapters))
    val chapters = chaptersFlow.collectAsLazyPagingItems()

    WakaTheme {
        DetailScreen(
            uiState = DetailUiState(
                mangaState = UiState.Content(
                    MangaDetailUi(
                        id = "1",
                        title = "One Piece",
                        description = "Gol D. Roger was known as the 'Pirate King', the strongest and most infamous being to have sailed the Grand Line...",
                        status = MangaStatus.ONGOING,
                        tags = listOf("Action", "Adventure", "Comedy"),
                        authors = listOf(AuthorRef(id = "1", name = "Eiichiro Oda")),
                        coverUrl = "https://example.com/cover.jpg",
                        lastChapter = "1110",
                    ),
                ),
                statsState = UiState.Content(
                    MangaStats(
                        follows = 12500,
                        ratingAverage = 9.2,
                    ),
                ),
                follow = FollowUiState.Following,
            ),
            onBack = {},
            onReadFirstChapter = {},
            onReadLatestChapter = {},
            onRetryManga = {},
            onRetryStats = {},
            chaptersState = ChapterListUiState(
                sortOrder = SortOrder.LATEST,
                readMarkerState = ReadMarkerState.Success(setOf("2")),
                totalChapters = 1110,
            ),
            chapters = chapters,
            onChapterClick = {},
            onExternalClick = {},
            onSortToggle = {},
            onFollowClick = {},
            onAuthorClick = {},
            snackbarHostState = SnackbarHostState(),
            readFirstEnabled = true,
            readLatestEnabled = false,
        )
    }
}