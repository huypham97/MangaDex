package com.waka.comic.feature.detail.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.waka.comic.core.common.openCustomTab
import com.waka.comic.feature.detail.presentation.chapters.ChapterListViewModel

/**
 * Nối ViewModel với [DetailScreen]. Tên `DetailRouteScreen` (không phải `DetailRoute`) để khỏi trùng với route
 * `DetailRoute(mangaId)` trong `Destinations.kt`. Mở Reader/Tác giả chưa có (Step 1.4 / Giai đoạn 4) nên chưa nhận callback.
 */
@Composable
fun DetailRouteScreen(
    onBack: () -> Unit,
    onChapterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    detailViewModel: DetailViewModel = hiltViewModel(),
    chapterViewModel: ChapterListViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()
    val chaptersState by chapterViewModel.uiState.collectAsStateWithLifecycle()
    val chapters = chapterViewModel.chapters.collectAsLazyPagingItems()

    var firstResume by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        if (firstResume) firstResume = false else chapterViewModel.refreshReadMarkers()
        onPauseOrDispose { }
    }

    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onReadFirstChapter = { /* Step 1.4 */ },
        onReadLatestChapter = { /* Step 1.4 */ },
        onRetryManga = detailViewModel::retryManga,
        onRetryStats = detailViewModel::retryStats,
        chaptersState = chaptersState,
        chapters = chapters,
        onChapterClick = { chapter -> onChapterClick(chapter.id) },
        onExternalClick = context::openCustomTab,
        onSortToggle = chapterViewModel::onSortToggle,
        modifier = modifier,
    )
}