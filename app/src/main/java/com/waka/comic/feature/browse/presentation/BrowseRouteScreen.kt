package com.waka.comic.feature.browse.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

/**
 * Nối [BrowseViewModel] với [BrowseScreen]. Điều hướng (kèm chống double navigation) do `AppNavHost` lo:
 * [onMangaClick] mở Detail, [onSearch] mở Search.
 */
@Composable
fun BrowseRouteScreen(
    onBack: () -> Unit,
    onMangaClick: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BrowseViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val items = viewModel.items.collectAsLazyPagingItems()
    BrowseScreen(
        uiState = uiState,
        items = items,
        onBack = onBack,
        onSearch = onSearch,
        onMangaClick = onMangaClick,
        onStatusSelected = viewModel::onStatusSelected,
        onTagSelected = viewModel::onTagSelected,
        onRetryTags = viewModel::retryTags,
        onClearFilters = viewModel::onClearFilters,
        modifier = modifier,
    )
}