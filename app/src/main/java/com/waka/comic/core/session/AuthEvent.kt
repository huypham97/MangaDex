package com.waka.comic.core.session

/** Sự kiện một lần của phiên đăng nhập, để UI báo cho người dùng. */
sealed interface AuthEvent {
    /** Phiên bị buộc đăng xuất vì refresh token không còn hợp lệ (PBI-04). */
    data object SessionExpired : AuthEvent
}
