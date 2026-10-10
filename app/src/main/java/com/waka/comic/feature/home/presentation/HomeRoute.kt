package com.waka.comic.feature.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.waka.comic.feature.home.presentation.model.HomeCategory

/**
 * Nối [HomeViewModel] với [HomeScreen]. Không tự điều hướng: nhận callback từ `MainShell`
 * (nơi `AppNavHost` truyền xuống để mở Chi tiết/Duyệt/Tìm kiếm trên NavHost gốc, không có BottomBar).
 */
@Composable
fun HomeRoute(
    onMangaClick: (String) -> Unit,
    onShowAll: (HomeCategory) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onMangaClick = onMangaClick,
        onShowAll = onShowAll,
        onSearch = onSearch,
        onRefresh = viewModel::refresh,
        onRetryBanner = viewModel::retryBanner,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}
