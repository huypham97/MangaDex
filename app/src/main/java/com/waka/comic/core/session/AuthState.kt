package com.waka.comic.core.session

/**
 * Trạng thái đăng nhập của toàn app – nguồn sự thật duy nhất là `SessionManager.authState` (D3).
 *
 * - [Unknown]: đang khởi tạo (đọc token + xác nhận bằng `GET /user/me`); UI hiển thị loading, không nhấp nháy nội dung sai.
 * - [LoggedOut]: chưa/không còn phiên.
 * - [LoggedIn]: đã đăng nhập; [LoggedIn.userId] có thể `null` khi `/user/me` chưa lấy được (D12).
 */
sealed interface AuthState {
    data object Unknown : AuthState
    data object LoggedOut : AuthState
    data class LoggedIn(val userId: String?) : AuthState
}
