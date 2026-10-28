package com.waka.comic.feature.detail.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.common.openCustomTab
import com.waka.comic.core.common.serverMessage
import com.waka.comic.feature.detail.presentation.chapters.ChapterListViewModel

/**
 * Nối ViewModel với [DetailScreen]. Tên `DetailRouteScreen` (không phải `DetailRoute`) để khỏi trùng với route
 * `DetailRoute(mangaId)` trong `Destinations.kt`. Mở Reader/Tác giả chưa có (Step 1.4 / Giai đoạn 4) nên chưa nhận callback.
 */
@Composable
fun DetailRouteScreen(
    onBack: () -> Unit,
    onChapterClick: (String) -> Unit,
    onLoginRequired: () -> Unit,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    detailViewModel: DetailViewModel = hiltViewModel(),
    chapterViewModel: ChapterListViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()
    val chaptersState by chapterViewModel.uiState.collectAsStateWithLifecycle()
    val chapters = chapterViewModel.chapters.collectAsLazyPagingItems()

    val snackbarHostState = remember { SnackbarHostState() }
    var shownError by remember { mutableStateOf<ShownError?>(null) }
    var shownMessage by remember { mutableStateOf<DetailEvent.ShownMessage?>(null) }
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(detailViewModel) {
        detailViewModel.events.collect { event ->
            when (event) {
                is DetailEvent.ShowError -> shownError = ShownError(event.error)
                is DetailEvent.ShownMessage -> shownMessage =
                    DetailEvent.ShownMessage(event.messageRes)

                DetailEvent.OpenLogin -> onLoginRequired()
            }
        }
    }

    // `asMessage()` là @Composable nên message được tính ở đây, rồi Snackbar hiện qua LaunchedEffect (Q3).
    val errorMessage = shownError?.error?.followMessage()
    LaunchedEffect(shownError) {
        if (errorMessage != null) snackbarHostState.showSnackbar(errorMessage)
    }

    LaunchedEffect(shownMessage) {
        shownMessage?.let { snackbarHostState.showSnackbar(context.getString(it.messageRes)) }
    }

    // D17: quay lại từ Reader/Custom Tab thì tải lại read markers. Bỏ qua lần resume đầu (ViewModel đã tự tải).
    var firstResume by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        if (firstResume) firstResume = false else {
            chapterViewModel.refreshReadMarkers()
            chapterViewModel.retryEdgesIfNeeded()
        }
        detailViewModel.onResumed() // bỏ cờ pendingFollow nếu quay lại mà vẫn LoggedOut (B16-13)
        onPauseOrDispose { }
    }

    DetailScreen(
        uiState = uiState,
        onBack = onBack,
        onReadFirstChapter = { chaptersState.firstChapterId?.let(onChapterClick) },
        onReadLatestChapter = { chaptersState.latestChapterId?.let(onChapterClick) },
        readFirstEnabled = chaptersState.firstChapterId != null,
        readLatestEnabled = chaptersState.latestChapterId != null,
        onRetryManga = detailViewModel::retryManga,
        onRetryStats = detailViewModel::retryStats,
        chaptersState = chaptersState,
        chapters = chapters,
        onChapterClick = { chapter -> onChapterClick(chapter.id) },
        onExternalClick = context::openCustomTab,
        onSortToggle = chapterViewModel::onSortToggle,
        onFollowClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            detailViewModel.onFollowClick()
        },
        onAuthorClick = onAuthorClick,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/** Bọc lỗi bằng class thường (so sánh theo tham chiếu) để hai lỗi giống nhau liên tiếp vẫn hiện Snackbar hai lần. */
private class ShownError(val error: AppError)

@Composable
private fun AppError.followMessage(): String = when {
    this is AppError.Http && code == 404 && serverMessage == null -> stringResource(R.string.follow_error_not_found)
    this is AppError.Unknown -> stringResource(R.string.follow_error_generic)
    else -> asMessage()
}