package com.waka.comic.feature.auth.presentation.profile

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.UiState
import com.waka.comic.feature.auth.domain.model.UserProfile

/**
 * State màn Cá nhân: thông tin tài khoản + dialog xác nhận đăng xuất.
 * Nút Đăng xuất luôn khả dụng kể cả khi tải profile lỗi (PBI-06).
 */
@Immutable
data class ProfileUiState(
    val profile: UiState<UserProfile> = UiState.Loading,
    val isLogoutDialogVisible: Boolean = false,
    val isLoggingOut: Boolean = false,
)
