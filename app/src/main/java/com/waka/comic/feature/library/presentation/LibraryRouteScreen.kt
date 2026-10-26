package com.waka.comic.feature.library.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.waka.comic.R
import com.waka.comic.core.common.AppError

@Composable
fun LibraryRouteScreen(
    onMangaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val items = viewModel.items.collectAsLazyPagingItems()
    val reading = viewModel.reading.collectAsStateWithLifecycle().value
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Quay lại tab/màn: nếu Detail đã đổi follow thì tải lại (S-1, S-2).
    LifecycleResumeEffect(viewModel) {
        viewModel.onResumed()
        onPauseOrDispose { }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is LibraryEvent.DeleteFailed -> {
                    val rateLimited = (event.error as? AppError.Http)?.code == 429
                    val message = if (rateLimited) {
                        context.getString(R.string.error_rate_limited)
                    } else {
                        context.getString(R.string.library_delete_failed, event.count)
                    }
                    snackbarHostState.showSnackbar(message)
                }
            }
        }
    }

    LibraryScreen(
        uiState = uiState,
        items = items,
        reading = reading,
        onTabSelect = viewModel::onTabSelected,
        onRemoveReading = viewModel::onRemoveReading,
        snackbarHostState = snackbarHostState,
        onMangaClick = onMangaClick,
        onEnterSelection = viewModel::onEnterSelection,
        onExitSelection = viewModel::onExitSelection,
        onToggle = viewModel::onToggle,
        onToggleAll = viewModel::onToggleAll,
        onConfirmDelete = viewModel::onConfirmDelete,
        modifier = modifier,
    )
}