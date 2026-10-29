package com.waka.comic.feature.reader.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.waka.comic.R
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.UiState
import com.waka.comic.core.common.asMessage
import com.waka.comic.core.designsystem.component.ErrorBlock
import com.waka.comic.core.designsystem.theme.WakaDetailButtonText
import com.waka.comic.core.designsystem.theme.WakaHomeAccent
import com.waka.comic.core.designsystem.theme.WakaTheme
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.reader.domain.model.ChapterNavigation
import com.waka.comic.feature.reader.presentation.components.ApplyImmersiveMode
import com.waka.comic.feature.reader.presentation.components.ApplyScreenBrightness
import com.waka.comic.feature.reader.presentation.components.ChapterDrawer
import com.waka.comic.feature.reader.presentation.components.ReaderBottomBar
import com.waka.comic.feature.reader.presentation.components.ReaderPage
import com.waka.comic.feature.reader.presentation.components.ReaderTopBar
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val AutoHideMillis = 3_000L

@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    onBack: () -> Unit,
    onTapScreen: () -> Unit,
    onAutoHideControls: () -> Unit,
    onNavigatePrev: () -> Unit,
    onNavigateNext: () -> Unit,
    onSelectChapter: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onDismissDrawer: () -> Unit,
    onToggleBrightnessPanel: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onBrightnessChangeFinished: () -> Unit,
    onRetry: () -> Unit,
    onPageRetry: () -> Unit,
    onSavePosition: (Int) -> Unit,
    onRestoreHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ApplyScreenBrightness(uiState.brightness)
    ApplyImmersiveMode(hideSystemBars = !uiState.isControlsVisible)

    LaunchedEffect(uiState.isControlsVisible, uiState.panel, uiState.isDrawerVisible) {
        if (uiState.isControlsVisible && uiState.panel == ReaderPanel.None && !uiState.isDrawerVisible) {
            delay(AutoHideMillis.milliseconds)
            onAutoHideControls()
        }
    }

    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Khôi phục vị trí đọc dở (Phase 8.1): cuộn tới trang đã lưu rồi báo bằng Snackbar. Xoá cờ TRƯỚC khi hiện Snackbar
    // (showSnackbar chờ tới khi tắt) để lưu vị trí được bật lại ngay.
    val restoredPage = uiState.restoredPage
    val restoredMessage = restoredPage?.let { stringResource(R.string.reader_position_restored, it + 1) }
    LaunchedEffect(restoredPage) {
        if (restoredPage != null && restoredMessage != null) {
            listState.scrollToItem(restoredPage)
            onRestoreHandled()
            snackbarHostState.showSnackbar(restoredMessage)
        }
    }

    // D1: lưu vị trí khi app dừng (đi nền, sang Detail...) và khi bấm Back. `firstVisibleItemIndex` đọc tại thời điểm gọi.
    val currentOnSave by rememberUpdatedState(onSavePosition)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        currentOnSave(listState.firstVisibleItemIndex)
    }
    val saveAndBack = {
        onSavePosition(listState.firstVisibleItemIndex)
        onBack()
    }
    BackHandler { saveAndBack() }

    val navigation = uiState.navigation
    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (val pages = uiState.pages) {
            UiState.Loading -> CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(32.dp),
                color = WakaHomeAccent,
                strokeWidth = 3.dp,
            )

            is UiState.Error -> Column(Modifier.align(Alignment.Center)) {
                ErrorBlock(message = pages.error.asMessage(), onRetry = onRetry)
            }

            is UiState.Content -> if (pages.data.pages.isEmpty()) {
                ReaderEmptyState(onOpenOther = onBack, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) { detectTapGestures(onTap = { onTapScreen() }) },
                ) {
                    items(pages.data.pages, key = { it.fileName }) { page ->
                        ReaderPage(url = page.url, onRetry = onPageRetry)
                    }
                    item(key = "reader_footer") {
                        ReaderFooter(
                            isLast = navigation?.isLast == true,
                            hasNext = navigation?.nextId != null,
                            onNext = onNavigateNext,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.isControlsVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            ReaderTopBar(mangaTitle = uiState.mangaTitle, onBack = saveAndBack)
        }
        AnimatedVisibility(
            visible = uiState.isControlsVisible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            ReaderBottomBar(
                chapter = uiState.chapter,
                canGoPrev = navigation?.previousId != null,
                canGoNext = navigation?.nextId != null,
                panel = uiState.panel,
                brightness = uiState.brightness,
                onPrev = onNavigatePrev,
                onNext = onNavigateNext,
                onOpenDrawer = onOpenDrawer,
                onToggleBrightnessPanel = onToggleBrightnessPanel,
                onBrightnessChange = onBrightnessChange,
                onBrightnessChangeFinished = onBrightnessChangeFinished,
            )
        }

        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())

        if (uiState.isDrawerVisible && navigation != null) {
            ChapterDrawer(
                chapters = navigation.chapters,
                currentChapterId = uiState.chapter?.id.orEmpty(),
                lastChapter = uiState.lastChapter,
                readChapterIds = uiState.readChapterIds,
                onSelectChapter = { id ->
                    onDismissDrawer()
                    if (id != uiState.chapter?.id) onSelectChapter(id)
                },
                onDismiss = onDismissDrawer,
            )
        }
    }
}

/** Cuối chương: nút "Chương tiếp theo" nếu còn chương, "Đã hết truyện" nếu là chương cuối (D6). */
@Composable
private fun ReaderFooter(isLast: Boolean, hasNext: Boolean, onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            isLast -> Text(
                text = stringResource(R.string.reader_end_of_story),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            hasNext -> Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WakaHomeAccent,
                    contentColor = WakaDetailButtonText,
                ),
            ) { Text(stringResource(R.string.reader_next_chapter)) }
        }
    }
}

/** Chương chưa có ảnh (S19) + "Mở chap khác": quay về Detail để chọn chương khác (D5). */
@Composable
private fun ReaderEmptyState(onOpenOther: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.reader_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onOpenOther,
            colors = ButtonDefaults.buttonColors(
                containerColor = WakaHomeAccent,
                contentColor = WakaDetailButtonText
            ),
        ) { Text(stringResource(R.string.reader_open_other)) }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 900)
@Composable
private fun ReaderScreenPreview() {
    val chapter = Chapter(
        id = "ch-12",
        volume = "Vol. 1",
        number = "12",
        title = "Cái chết của mưa",
        pages = 20,
        externalUrl = null,
        isUnavailable = false,
    )
    WakaTheme {
        ReaderScreen(
            uiState = ReaderUiState(
                mangaTitle = "Đại chiến tinh túy",
                chapter = chapter,
                pages = UiState.Content(
                    ReaderPagesUi(
                        pages = listOf(
                            ReaderPageUi(
                                fileName = "page-1.jpg",
                                url = "https://example.com/page-1.jpg"
                            ),
                            ReaderPageUi(
                                fileName = "page-2.jpg",
                                url = "https://example.com/page-2.jpg"
                            ),
                        ),
                        fetchedAtMillis = System.currentTimeMillis(),
                    ),
                ),
                navigation = ChapterNavigation(
                    previousId = "ch-11",
                    nextId = "ch-13",
                    isFirst = false,
                    isLast = false,
                    chapters = listOf(chapter),
                ),
                isControlsVisible = true,
            ),
            onBack = {},
            onTapScreen = {},
            onAutoHideControls = {},
            onNavigatePrev = {},
            onNavigateNext = {},
            onSelectChapter = {},
            onOpenDrawer = {},
            onDismissDrawer = {},
            onToggleBrightnessPanel = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
            onRetry = {},
            onPageRetry = {},
            onSavePosition = {},
            onRestoreHandled = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 700)
@Composable
private fun ReaderScreenEmptyPreview() {
    WakaTheme {
        ReaderScreen(
            uiState = ReaderUiState(
                mangaTitle = "Đại chiến tinh túy",
                pages = UiState.Content(ReaderPagesUi(emptyList(), System.currentTimeMillis())),
            ),
            onBack = {},
            onTapScreen = {},
            onAutoHideControls = {},
            onNavigatePrev = {},
            onNavigateNext = {},
            onSelectChapter = {},
            onOpenDrawer = {},
            onDismissDrawer = {},
            onToggleBrightnessPanel = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
            onRetry = {},
            onPageRetry = {},
            onSavePosition = {},
            onRestoreHandled = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 600)
@Composable
private fun ReaderScreenLoadingPreview() {
    WakaTheme {
        ReaderScreen(
            uiState = ReaderUiState(
                mangaTitle = "Đại chiến tinh túy",
                pages = UiState.Loading,
            ),
            onBack = {},
            onTapScreen = {},
            onAutoHideControls = {},
            onNavigatePrev = {},
            onNavigateNext = {},
            onSelectChapter = {},
            onOpenDrawer = {},
            onDismissDrawer = {},
            onToggleBrightnessPanel = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
            onRetry = {},
            onPageRetry = {},
            onSavePosition = {},
            onRestoreHandled = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 600)
@Composable
private fun ReaderScreenErrorPreview() {
    WakaTheme {
        ReaderScreen(
            uiState = ReaderUiState(
                mangaTitle = "Đại chiến tinh túy",
                pages = UiState.Error(AppError.Network),
            ),
            onBack = {},
            onTapScreen = {},
            onAutoHideControls = {},
            onNavigatePrev = {},
            onNavigateNext = {},
            onSelectChapter = {},
            onOpenDrawer = {},
            onDismissDrawer = {},
            onToggleBrightnessPanel = {},
            onBrightnessChange = {},
            onBrightnessChangeFinished = {},
            onRetry = {},
            onPageRetry = {},
            onSavePosition = {},
            onRestoreHandled = {},
        )
    }
}
