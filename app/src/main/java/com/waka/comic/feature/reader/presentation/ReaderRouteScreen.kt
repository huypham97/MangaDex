package com.waka.comic.feature.reader.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ReaderRouteScreen(
    onBack: () -> Unit,
    onNavigateToChapter: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Quay lại app sau một lúc: at-home quá 14 phút thì lấy lại (D4).
    LifecycleResumeEffect(Unit) {
        viewModel.onResume()
        onPauseOrDispose { }
    }

    ReaderScreen(
        uiState = uiState,
        onBack = onBack,
        onTapScreen = viewModel::onTapScreen,
        onAutoHideControls = viewModel::onAutoHideControls,
        onNavigatePrev = { uiState.navigation?.previousId?.let(onNavigateToChapter) },
        onNavigateNext = { uiState.navigation?.nextId?.let(onNavigateToChapter) },
        onSelectChapter = onNavigateToChapter,
        onOpenDrawer = viewModel::onOpenDrawer,
        onDismissDrawer = viewModel::onDismissDrawer,
        onToggleBrightnessPanel = viewModel::onToggleBrightnessPanel,
        onBrightnessChange = viewModel::onBrightnessChange,
        onBrightnessChangeFinished = viewModel::onBrightnessChangeFinished,
        onRetry = viewModel::retryChapter,
        onPageRetry = viewModel::onPageRetry,
        onSavePosition = viewModel::saveReadingPosition,
        onRestoreHandled = viewModel::onRestoreHandled,
        onOpenSettings = viewModel::onOpenSettings,
        onDismissSettings = viewModel::onDismissSettings,
        onReaderModeChange = viewModel::onReaderModeChange,
        onBackgroundChange = viewModel::onBackgroundChange,
        onLockRotationChange = viewModel::onLockRotationChange,
        onKeepScreenOnChange = viewModel::onKeepScreenOnChange,
        onVolumeKeysChange = viewModel::onVolumeKeysChange,
        modifier = modifier,
    )
}