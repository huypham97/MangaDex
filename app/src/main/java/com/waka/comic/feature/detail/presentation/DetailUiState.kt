package com.waka.comic.feature.detail.presentation

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState
import com.waka.comic.feature.detail.domain.model.MangaStats
import com.waka.comic.feature.detail.presentation.model.MangaDetailUi

/** Ba khối tải độc lập (D7): thông tin truyện, thống kê, số chương. Lỗi một khối không ảnh hưởng khối khác. */
@Immutable
data class DetailUiState(
    val mangaState: UiState<MangaDetailUi> = UiState.Loading,
    val statsState: UiState<MangaStats> = UiState.Loading,
    val follow: FollowUiState = FollowUiState.Unavailable,
)
