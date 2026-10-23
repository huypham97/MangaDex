package com.waka.comic.feature.author.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun AuthorRouteScreen(
    onClose: () -> Unit,
    onMangaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthorViewModel = hiltViewModel(),
) {
    val profile = viewModel.profile.collectAsStateWithLifecycle().value
    val total = viewModel.totalWorks.collectAsStateWithLifecycle().value
    val works = viewModel.items.collectAsLazyPagingItems()
    AuthorScreen(
        profile = profile,
        totalWorks = total,
        works = works,
        onClose = onClose,
        onRetryProfile = viewModel::retryProfile,
        onMangaClick = onMangaClick,
        modifier = modifier,
    )
}