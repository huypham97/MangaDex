package com.waka.comic.feature.auth.domain.usecase

import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.SessionManager
import javax.inject.Inject

/**
 * Khôi phục phiên khi mở app (gọi từ `WakaApp`): chạy `SessionManager.init()` rồi, nếu đã đăng nhập
 * nhưng chưa biết `userId` (offline lúc mở app, hoặc `/user/me` lỗi), thử lấy lại một lần (D12/D14).
 * Thất bại thì bỏ qua – app vẫn dùng được, màn Cá nhân sẽ thử lại khi mở.
 */
class RestoreSessionUseCase @Inject constructor(
    private val sessionManager: SessionManager,
    private val getProfile: GetProfileUseCase,
) {
    suspend operator fun invoke() {
        sessionManager.init()
        val state = sessionManager.authState.value
        if (state is AuthState.LoggedIn && state.userId == null) getProfile()
    }
}
