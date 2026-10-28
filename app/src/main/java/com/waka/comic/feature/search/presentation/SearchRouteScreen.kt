package com.waka.comic.feature.search.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

/**
 * Nối [SearchViewModel] với [SearchScreen]. Điều hướng (kèm chống double navigation) do `AppNavHost` lo.
 * [onClose] đóng Search; [onAuthorClick] mở `AuthorRoute` (placeholder, PBI-17).
 */
@Composable
fun SearchRouteScreen(
    onClose: () -> Unit,
    onMangaClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val manga = viewModel.resultsManga.collectAsLazyPagingItems()
    val authors = viewModel.resultsAuthors.collectAsLazyPagingItems()
    val history = viewModel.history.collectAsStateWithLifecycle().value
    val discover = viewModel.discover.collectAsStateWithLifecycle().value
    SearchScreen(
        uiState = uiState,
        manga = manga,
        authors = authors,
        history = history,
        discover = discover,
        onRetryDiscover = viewModel::retryDiscover,
        onHistoryClick = viewModel::onHistoryClick,
        onClearHistory = viewModel::onClearHistory,
        onQueryChange = viewModel::onQueryChange,
        onSubmit = viewModel::onSubmit,
        onClear = viewModel::onClear,
        onClose = onClose,
        onTabSelected = viewModel::onTabSelected,
        onRetrySuggestions = viewModel::retrySuggestions,
        onMangaClick = onMangaClick,
        onAuthorClick = onAuthorClick,
        modifier = modifier,
    )
}