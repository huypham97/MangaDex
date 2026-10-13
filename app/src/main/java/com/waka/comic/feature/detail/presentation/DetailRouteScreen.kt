package com.waka.comic.feature.detail.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Nối ViewModel với [DetailScreen]. Tên `DetailRouteScreen` (không phải `DetailRoute`) để khỏi trùng với route
 * `DetailRoute(mangaId)` trong `Destinations.kt`. Mở Reader/Tác giả chưa có (Step 1.4 / Giai đoạn 4) nên chưa nhận callback.
 */
@Composable
fun DetailRouteScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onReadFirstChapter = { /* Step 1.4 */ },
        onReadLatestChapter = { /* Step 1.4 */ },
        onRetryManga = viewModel::retryManga,
        onRetryStats = viewModel::retryStats,
        onRetryChapters = viewModel::retryChapters,
        modifier = modifier,
    )
}