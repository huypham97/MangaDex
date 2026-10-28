package com.waka.comic.feature.detail.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.AppError

/** Trạng thái nút ♥. */
@Immutable
sealed interface FollowUiState {
    /** ♥ rỗng, tap → Login (H16-8, không gọi mạng). */
    data object LoggedOut : FollowUiState

    /** `AuthState.Unknown`: ẩn ♥ và bỏ qua tap (B16-14). Màn cũng ẩn ♥ khi `mangaState` lỗi (B16-15). */
    data object Unavailable : FollowUiState

    data object Checking : FollowUiState
    data object Following : FollowUiState
    data object NotFollowing : FollowUiState

    /** Optimistic: icon đã đổi sang [target], khóa tap (Q2). */
    data class Updating(val target: Boolean) : FollowUiState

    /** Kiểm tra thất bại: ♥ rỗng, tap → thử follow lại (B16-9). */
    data object CheckFailed : FollowUiState
}

/** Sự kiện một lần của màn Chi tiết. */
sealed interface DetailEvent {
    data class ShowError(val error: AppError) : DetailEvent
    data class ShownMessage(@StringRes val messageRes: Int): DetailEvent
    data object OpenLogin : DetailEvent
}