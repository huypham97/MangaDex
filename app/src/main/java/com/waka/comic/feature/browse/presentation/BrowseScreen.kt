package com.waka.comic.feature.browse.presentation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.waka.comic.R
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.ChipOption
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.FullScreenError
import com.waka.comic.core.designsystem.component.MangaGridCard
import com.waka.comic.core.designsystem.component.ScrollableTabs
import com.waka.comic.core.designsystem.component.ToggleChips
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.preview.PreviewSamples
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaHomeGradientTop
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.Tag
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.paging.PagingFooter
import com.waka.comic.feature.browse.domain.model.BrowseCategory
import com.waka.comic.feature.browse.domain.model.BrowseStatus
import kotlinx.coroutines.flow.flowOf

private const val ALL_TAB_ID = ""
private val GridPadding = 16.dp
private val GridSpacing = 20.dp
private val PanelShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
private val BackdropHeight = 240.dp

/**
 * Màn Browse full-screen (không BottomBar): top bar + (RECOMMENDED: tab thể loại + toggle trạng thái) + lưới 2 cột.
 * Trạng thái làm mới (đổi bộ lọc/lần đầu): Loading → skeleton, Error → [FullScreenError], rỗng → [EmptyView].
 * Khi `refresh` đang Loading/Error thì KHÔNG vẽ item cũ (B09-6: không hiện dữ liệu của bộ lọc trước).
 */
@Composable
fun BrowseScreen(
    uiState: BrowseUiState,
    items: LazyPagingItems<BrowseItemUi>,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onMangaClick: (String) -> Unit,
    onStatusSelected: (BrowseStatus) -> Unit,
    onTagSelected: (String?) -> Unit,
    onRetryTags: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    Box(
        modifier
            .fillMaxSize()
            .background(WakaHomeBackground)
    ) {
        // Nền nâu tan dần về đen phía sau top bar và tab (theo ảnh UI).
        Box(
            Modifier
                .fillMaxWidth()
                .height(BackdropHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            WakaHomeGradientTop,
                            WakaHomeBackground,
                        )
                    )
                ),
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            BrowseTopBar(
                title = stringResource(uiState.category.titleRes()),
                onBack = onBack,
                onSearch = onSearch,
            )
            if (uiState.showFilters) {
                GenreTabs(uiState, onTagSelected, onRetryTags)
            }
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(PanelShape)
                    .background(WakaHomePanel)
            ) {
                if (uiState.showFilters) {
                    StatusChips(uiState.status, onStatusSelected)
                }
                val refresh = items.loadState.refresh
                Box(Modifier.fillMaxSize()) {
                    when {
                        refresh is LoadState.Loading -> SkeletonGrid()
                        refresh is LoadState.Error -> FullScreenError(
                            message = ErrorMapper.map(refresh.error).asMessage(),
                            onRetry = { items.retry() },
                        )

                        items.itemCount == 0 -> EmptyView(
                            message = stringResource(R.string.browse_empty),
                            actionLabel = if (uiState.hasActiveFilter) stringResource(R.string.browse_clear_filters) else null,
                            onAction = if (uiState.hasActiveFilter) onClearFilters else null,
                        )

                        else -> LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = gridState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = GridPadding,
                                end = GridPadding,
                                top = 16.dp,
                                bottom = GridPadding + WindowInsets.navigationBars.asPaddingValues()
                                    .calculateBottomPadding(),
                            ),
                            horizontalArrangement = Arrangement.spacedBy(GridSpacing),
                            verticalArrangement = Arrangement.spacedBy(GridSpacing),
                        ) {
                            items(
                                count = items.itemCount,
                                key = items.itemKey { it.item.id }) { index ->
                                items[index]?.let { ui ->
                                    MangaGridCard(
                                        item = ui.item,
                                        coverUrl = ui.coverUrl,
                                        onClick = { onMangaClick(ui.item.id) },
                                    )
                                }
                            }
                            item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
                                PagingFooter(
                                    loadState = items.loadState.append,
                                    onRetry = { items.retry() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@StringRes
private fun BrowseCategory.titleRes(): Int = when (this) {
    BrowseCategory.LATEST -> R.string.browse_title_latest
    BrowseCategory.COMPLETED -> R.string.browse_title_completed
    BrowseCategory.RECOMMENDED -> R.string.browse_title_recommended
}

@Composable
private fun BrowseTopBar(title: String, onBack: () -> Unit, onSearch: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.common_back_cd),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
        )
        IconButton(onClick = onSearch, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(
                Icons.Filled.Search,
                contentDescription = stringResource(R.string.home_search_cd),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Tab thể loại trên nền gradient (ngoài panel). Loading/Error/rỗng → chỉ "Tất cả" (B09-1, B09-2). */
@Composable
private fun GenreTabs(
    uiState: BrowseUiState,
    onTagSelected: (String?) -> Unit,
    onRetryTags: () -> Unit,
) {
    val allLabel = stringResource(R.string.browse_tab_all)
    val tags = (uiState.tagsState as? UiState.Content)?.data.orEmpty()
    val tabs = remember(tags, allLabel) {
        listOf(ChipOption(ALL_TAB_ID, allLabel)) + tags.map {
            ChipOption(
                it.id,
                it.name,
            )
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        ScrollableTabs(
            tabs = tabs,
            selectedId = uiState.selectedTagId ?: ALL_TAB_ID,
            onSelect = { id -> onTagSelected(id.takeIf { it != ALL_TAB_ID }) },
            modifier = Modifier.weight(1f),
        )
        if (uiState.tagsState is UiState.Error) {
            TextButton(onClick = onRetryTags) { Text(stringResource(R.string.common_retry)) }
        }
    }
}

/** Toggle trạng thái trong panel, hai chip chia đều chiều ngang. */
@Composable
private fun StatusChips(status: BrowseStatus?, onStatusSelected: (BrowseStatus) -> Unit) {
    val ongoingLabel = stringResource(R.string.browse_status_ongoing)
    val completedLabel = stringResource(R.string.browse_status_completed)
    val options = remember(ongoingLabel, completedLabel) {
        listOf(
            ChipOption(BrowseStatus.ONGOING.name, ongoingLabel),
            ChipOption(BrowseStatus.COMPLETED.name, completedLabel),
        )
    }
    ToggleChips(
        options = options,
        selectedId = status?.name,
        onSelect = { name ->
            BrowseStatus.entries.firstOrNull { it.name == name }?.let(onStatusSelected)
        },
        modifier = Modifier.padding(start = GridPadding, end = GridPadding, top = 16.dp)
    )
}

@Composable
private fun SkeletonGrid() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = GridPadding, end = GridPadding, top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(GridSpacing),
        verticalArrangement = Arrangement.spacedBy(GridSpacing),
        userScrollEnabled = false,
    ) {
        items(6) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .skeletonPulse()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}

//-----------------------Preview-----------------------------

private val PreviewTags: List<Tag> = listOf(
    Tag("tag-1", "Action"),
    Tag("tag-2", "Fantasy"),
    Tag("tag-3", "Romance"),
    Tag("tag-4", "Comedy"),
)

@Composable
private fun rememberPreviewBrowseItems(
    count: Int = 8,
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = true),
): LazyPagingItems<BrowseItemUi> {
    val data = remember(count, refresh) {
        PagingData.from(
            List(count) { index ->
                BrowseItemUi(
                    item = PreviewSamples.mangaListItem(
                        id = "manga-$index",
                        title = "Truyện mẫu ${index + 1}",
                    ),
                    coverUrl = null,
                )
            },
            sourceLoadStates = LoadStates(
                refresh = refresh,
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true),
            ),
        )
    }
    val flow = remember(data) { flowOf(data) }
    return flow.collectAsLazyPagingItems()
}

@Composable
private fun PreviewBrowseScreen(
    uiState: BrowseUiState,
    items: LazyPagingItems<BrowseItemUi>,
) {
    WakaTheme {
        BrowseScreen(
            uiState = uiState,
            items = items,
            onBack = {},
            onSearch = {},
            onMangaClick = {},
            onStatusSelected = {},
            onTagSelected = {},
            onRetryTags = {},
            onClearFilters = {},
        )
    }
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenLatestPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.LATEST,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenCompletedPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.COMPLETED,
            status = BrowseStatus.COMPLETED,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenRecommendedWithFiltersPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.RECOMMENDED,
            status = BrowseStatus.ONGOING,
            selectedTagId = "tag-2",
            tagsState = UiState.Content(PreviewTags),
            hasActiveFilter = true,
        ),
        items = rememberPreviewBrowseItems(),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenTagsLoadingPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.RECOMMENDED,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenTagsErrorPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.RECOMMENDED,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Error(com.waka.comic.core.common.AppError.Network),
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenLoadingPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.LATEST,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(count = 0, refresh = LoadState.Loading),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenErrorPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.LATEST,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(
            count = 0,
            refresh = LoadState.Error(java.io.IOException("network")),
        ),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenEmptyWithFilterPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.RECOMMENDED,
            status = BrowseStatus.COMPLETED,
            selectedTagId = "tag-3",
            tagsState = UiState.Content(PreviewTags),
            hasActiveFilter = true,
        ),
        items = rememberPreviewBrowseItems(count = 0),
    )
}

@Preview(widthDp = 380, heightDp = 720, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun BrowseScreenEmptyWithoutFilterPreview() {
    PreviewBrowseScreen(
        uiState = BrowseUiState(
            category = BrowseCategory.LATEST,
            status = null,
            selectedTagId = null,
            tagsState = UiState.Loading,
            hasActiveFilter = false,
        ),
        items = rememberPreviewBrowseItems(count = 0),
    )
}
