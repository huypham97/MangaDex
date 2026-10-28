package com.waka.comic.feature.search.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.AvatarPlaceholder
import com.waka.comic.core.designsystem.component.ChipOption
import com.waka.comic.core.designsystem.component.EmptyView
import com.waka.comic.core.designsystem.component.FullScreenError
import com.waka.comic.core.designsystem.component.MangaGridCard
import com.waka.comic.core.designsystem.component.MangaListRow
import com.waka.comic.core.designsystem.component.ScrollableTabs
import com.waka.comic.core.designsystem.component.skeletonPulse
import com.waka.comic.core.designsystem.preview.PreviewData
import com.waka.comic.core.designsystem.theme.WakaFieldContainer
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaHomeBackground
import com.waka.comic.core.designsystem.theme.WakaHomePanel
import com.waka.comic.core.designsystem.theme.WakaTextHint
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.paging.PagingFooter
import com.waka.comic.core.paging.rememberPreviewPagingItems
import com.waka.comic.feature.search.domain.model.AuthorItem
import com.waka.comic.feature.search.domain.model.SearchHistoryItem
import com.waka.comic.feature.search.presentation.components.SearchIdleContent

const val SearchInputTag = "search_input"
private val SidePadding = 16.dp
private val PanelShape = RoundedCornerShape(16.dp)

/**
 * Màn Search full-screen. Idle: gợi ý nhập; Suggesting: danh sách gợi ý (≤10); Results: tab Tất cả (lưới) / Tác giả (danh sách).
 * Mic bị ẩn (Q13). Khi đang có kết quả hoặc gợi ý, vùng nội dung KHÔNG vẽ dữ liệu của từ khoá trước (B10-9..11).
 */
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    manga: LazyPagingItems<SearchItemUi>,
    authors: LazyPagingItems<AuthorItem>,
    history: List<SearchHistoryItem>,
    discover: UiState<SearchDiscover>,
    onRetryDiscover: () -> Unit,
    onHistoryClick: (String) -> Unit,
    onClearHistory: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    onTabSelected: (SearchTab) -> Unit,
    onRetrySuggestions: () -> Unit,
    onMangaClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Column(
        modifier
            .fillMaxSize()
            .background(WakaHomeBackground)
            .statusBarsPadding()
    ) {
        SearchBar(
            query = uiState.query,
            onQueryChange = onQueryChange,
            onSubmit = {
                onSubmit()
                keyboard?.hide()
                focusManager.clearFocus()
            },
            onClear = onClear,
            onClose = onClose,
            autoFocus = uiState.mode == SearchMode.Idle && uiState.query.isEmpty(),
        )
        when (uiState.mode) {
            SearchMode.Idle -> SearchIdleContent(
                history = history,
                discover = discover,
                onHistoryChipClick = { keyword ->
                    onHistoryClick(keyword)
                    keyboard?.hide()
                    focusManager.clearFocus()
                },
                onClearHistory = onClearHistory,
                onRetryDiscover = onRetryDiscover,
                onMangaClick = onMangaClick,
            )

            SearchMode.Suggesting -> Suggestions(
                uiState.suggestions,
                onRetrySuggestions,
                onMangaClick
            )

            SearchMode.Results -> Results(
                uiState.tab,
                manga,
                authors,
                onTabSelected,
                onMangaClick,
                onAuthorClick,
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
    autoFocus: Boolean,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (autoFocus) focusRequester.requestFocus() }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = SidePadding, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .height(44.dp)
                .clip(CircleShape)
                .background(WakaFieldContainer)
                .padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Filled.Search,
                contentDescription = null,
                tint = WakaTextHint,
                modifier = Modifier.size(20.dp),
            )
            Box(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        stringResource(R.string.search_hint),
                        color = WakaTextHint,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(WakaHomeAccent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .testTag(SearchInputTag),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.search_clear_cd),
                        tint = WakaTextHint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        TextButton(onClick = onClose) {
            Text(
                stringResource(R.string.search_close),
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun Suggestions(
    state: UiState<List<SearchItemUi>>,
    onRetry: () -> Unit,
    onMangaClick: (String) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(horizontal = SidePadding)
    ) {
        when (state) {
            UiState.Loading -> Box(
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                CircularProgressIndicator(
                    Modifier.size(24.dp),
                    color = WakaHomeAccent,
                    strokeWidth = 2.dp,
                )
            }

            is UiState.Error -> FullScreenError(
                message = state.error.asMessage(),
                onRetry = onRetry,
            )

            is UiState.Content -> if (state.data.isEmpty()) {
                EmptyView(message = stringResource(R.string.search_empty))
            } else {
                LazyColumn(
                    Modifier
                        .fillMaxWidth()
                        .clip(PanelShape)
                        .background(WakaHomePanel),
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.data, key = { it.item.id }) { ui ->
                        MangaListRow(
                            coverUrl = ui.coverUrl,
                            title = ui.item.title,
                            subtitle = ui.item.authors.joinToString(", ") { it.name }
                                .ifBlank { null },
                            meta = ui.item.tags.joinToString(", ") { it.name }.ifBlank { null },
                            onClick = { onMangaClick(ui.item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Results(
    tab: SearchTab,
    manga: LazyPagingItems<SearchItemUi>,
    authors: LazyPagingItems<AuthorItem>,
    onTabSelected: (SearchTab) -> Unit,
    onMangaClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
) {
    val allLabel = stringResource(R.string.search_tab_all)
    val authorsLabel = stringResource(R.string.search_tab_authors)
    val tabs = remember(allLabel, authorsLabel) {
        listOf(
            ChipOption(SearchTab.ALL.name, allLabel),
            ChipOption(SearchTab.AUTHORS.name, authorsLabel),
        )
    }
    ScrollableTabs(
        tabs = tabs,
        selectedId = tab.name,
        onSelect = { onTabSelected(SearchTab.valueOf(it)) },
    )
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            SearchTab.ALL -> MangaResults(manga, onMangaClick)
            SearchTab.AUTHORS -> AuthorResults(authors, onAuthorClick)
        }
    }
}

@Composable
fun MangaResults(items: LazyPagingItems<SearchItemUi>, onMangaClick: (String) -> Unit) {
    val gridState = rememberLazyGridState()
    val refresh = items.loadState.refresh
    when {
        refresh is LoadState.Loading -> SkeletonGrid()
        refresh is LoadState.Error -> FullScreenError(
            message = ErrorMapper.map(refresh.error).asMessage(),
            onRetry = { items.retry() },
        )

        items.itemCount == 0 -> EmptyView(message = stringResource(R.string.search_empty))
        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SidePadding,
                end = SidePadding,
                top = 16.dp,
                bottom = SidePadding + WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding(),
            ),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(count = items.itemCount, key = items.itemKey { it.item.id }) { index ->
                items[index]?.let { ui ->
                    MangaGridCard(
                        item = ui.item,
                        coverUrl = ui.coverUrl,
                        onClick = { onMangaClick(ui.item.id) },
                    )
                }
            }
            item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
                PagingFooter(loadState = items.loadState.append, onRetry = { items.retry() })
            }
        }
    }
}

@Composable
fun AuthorResults(items: LazyPagingItems<AuthorItem>, onAuthorClick: (String) -> Unit) {
    val refresh = items.loadState.refresh
    when {
        refresh is LoadState.Loading -> Box(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            CircularProgressIndicator(
                Modifier.size(28.dp),
                color = WakaHomeAccent,
                strokeWidth = 2.dp,
            )
        }

        refresh is LoadState.Error -> FullScreenError(
            message = ErrorMapper.map(refresh.error).asMessage(),
            onRetry = { items.retry() },
        )

        items.itemCount == 0 -> EmptyView(message = stringResource(R.string.search_empty))
        else -> LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = SidePadding,
                end = SidePadding,
                top = 16.dp,
                bottom = SidePadding + WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(count = items.itemCount, key = items.itemKey { it.id }) { index ->
                items[index]?.let { author ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAuthorClick(author.id) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AvatarPlaceholder(
                            imageUrl = author.imageUrl,
                            contentDescription = author.name,
                            size = 72.dp,
                        )
                        Text(
                            text = author.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            item(key = "footer") {
                PagingFooter(
                    loadState = items.loadState.append,
                    onRetry = { items.retry() },
                )
            }
        }
    }
}

@Composable
private fun SkeletonGrid() {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = SidePadding, end = SidePadding, top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(SidePadding),
        userScrollEnabled = false,
    ) {
        items(6) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f)
                    .skeletonPulse()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

//--------------------------------- Preview ---------------------------------

@Composable
private fun SearchPreview(
    state: SearchUiState,
    mangaItems: List<SearchItemUi> = emptyList(),
    authorItems: List<AuthorItem> = emptyList(),
    history: List<SearchHistoryItem> = sampleHistory(),
    discover: UiState<SearchDiscover> = UiState.Content(sampleDiscover()),
    mangaError: Throwable? = null,
    mangaLoading: Boolean = false,
    authorsError: Throwable? = null,
    authorsLoading: Boolean = false,
) {
    WakaTheme {
        SearchScreen(
            uiState = state,
            manga = rememberPreviewPagingItems(
                data = mangaItems,
                error = mangaError,
                stayLoading = mangaLoading
            ),
            authors = rememberPreviewPagingItems(
                data = authorItems,
                error = authorsError,
                stayLoading = authorsLoading
            ),
            history = history,
            discover = discover,
            onRetryDiscover = {},
            onHistoryClick = {},
            onClearHistory = {},
            onQueryChange = {},
            onSubmit = {},
            onClear = {},
            onClose = {},
            onTabSelected = {},
            onRetrySuggestions = {},
            onMangaClick = {},
            onAuthorClick = {},
        )
    }
}

private fun searchItems(count: Int = 6): List<SearchItemUi> =
    PreviewData.mangas(count).map { SearchItemUi(item = it, coverUrl = null) }

private fun sampleAuthors(count: Int = 5): List<AuthorItem> =
    List(count) { AuthorItem(id = "author-$it", name = "Tác giả mẫu ${it + 1}", imageUrl = null) }

private fun sampleHistory(): List<SearchHistoryItem> = listOf(
    SearchHistoryItem("One Piece", 1L),
    SearchHistoryItem("Naruto", 2L),
    SearchHistoryItem("Solo Leveling", 3L),
)

private fun sampleDiscover(): SearchDiscover {
    val items = PreviewData.mangas(6).map { SearchItemUi(item = it, coverUrl = null) }
    return SearchDiscover(top = items.take(3), recommended = items.drop(3))
}

private fun resultsState(tab: SearchTab, query: String = "one punch") =
    SearchUiState(
        query = query,
        mode = SearchMode.Results,
        tab = tab,
        suggestions = UiState.Content(emptyList())
    )

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchIdlePreview() {
    SearchPreview(
        SearchUiState(
            query = "",
            mode = SearchMode.Idle,
            tab = SearchTab.ALL,
            suggestions = UiState.Content(emptyList()),
        )
    )
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchSuggestingPreview() {
    SearchPreview(
        SearchUiState(
            query = "one punch",
            mode = SearchMode.Suggesting,
            tab = SearchTab.ALL,
            suggestions = UiState.Content(searchItems(4)),
        ),
    )
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchSuggestingLoadingPreview() {
    SearchPreview(
        SearchUiState(
            query = "one punch",
            mode = SearchMode.Suggesting,
            tab = SearchTab.ALL,
            suggestions = UiState.Loading,
        )
    )
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchSuggestingErrorPreview() {
    SearchPreview(
        SearchUiState(
            query = "one punch",
            mode = SearchMode.Suggesting,
            tab = SearchTab.ALL,
            suggestions = UiState.Error(AppError.Network),
        ),
    )
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchSuggestingEmptyPreview() {
    SearchPreview(
        SearchUiState(
            query = "zzz",
            mode = SearchMode.Suggesting,
            tab = SearchTab.ALL,
            suggestions = UiState.Content(emptyList()),
        ),
    )
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAllPreview() {
    SearchPreview(resultsState(SearchTab.ALL), mangaItems = searchItems(6))
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAllEmptyPreview() {
    SearchPreview(resultsState(SearchTab.ALL))
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAllLoadingPreview() {
    SearchPreview(resultsState(SearchTab.ALL), mangaLoading = true)
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAllErrorPreview() {
    SearchPreview(resultsState(SearchTab.ALL), mangaError = RuntimeException("Mất kết nối"))
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAuthorsPreview() {
    SearchPreview(resultsState(SearchTab.AUTHORS), authorItems = sampleAuthors(5))
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAuthorsEmptyPreview() {
    SearchPreview(resultsState(SearchTab.AUTHORS))
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAuthorsLoadingPreview() {
    SearchPreview(resultsState(SearchTab.AUTHORS), authorsLoading = true)
}

@Preview(widthDp = 360, heightDp = 640, showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun SearchResultsAuthorsErrorPreview() {
    SearchPreview(resultsState(SearchTab.AUTHORS), authorsError = RuntimeException("Mất kết nối"))
}
