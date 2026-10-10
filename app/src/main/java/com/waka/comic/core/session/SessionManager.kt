package com.waka.comic.core.session

import com.waka.comic.core.common.Resource
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Nguồn sự thật duy nhất về phiên đăng nhập (D3). Mọi nơi (Bottom Tab, Tủ truyện, ♥, Reader,
 * Room cleanup) chỉ *quan sát* [authState]; không nơi nào tự giữ cờ "đã đăng nhập".
 */
interface SessionManager {
    val authState: StateFlow<AuthState>

    /** Sự kiện một lần (vd phiên hết hạn) để UI báo người dùng; không có replay. */
    val authEvents: SharedFlow<AuthEvent>

    /**
     * Chạy đúng 1 lần (D13): nạp token → có token thì xác nhận bằng `GET /user/me` (401 sẽ tự refresh qua
     * `TokenAuthenticator`) → phát [AuthState]. Offline/lỗi mạng + có token → giữ LoggedIn (D14).
     */
    suspend fun init()

    /**
     * Đăng nhập (OAuth password grant). Thất bại trả [Resource.Error] mang `AppError`.
     * Phát `LoggedIn(null)` ngay khi lưu được token (D12), rồi lấy `userId` qua `/user/me`; lỗi bước này không làm mất phiên.
     */
    suspend fun login(username: String, password: String): Resource<Unit>

    /**
     * Đăng xuất: xoá token + dữ liệu local, luôn thành công (D8). Không gọi server: revoke token chưa có tài liệu
     * cho personal client [CẦN CHỐT].
     */
    suspend fun logout(): Resource<Unit>

    /** Phiên hết hạn (refresh bị từ chối / 401 sau refresh): xoá dữ liệu local → LoggedOut, phát [AuthEvent.SessionExpired]. */
    suspend fun expire()

    fun currentTokens(): AuthTokens?

    fun isLoggedIn(): Boolean

    /**
     * Bổ sung `userId` khi đang `LoggedIn(null)` (D12: `/user/me` chưa lấy được lúc login/khởi động).
     * Không đổi gì ở trạng thái khác, để kết quả muộn của tài khoản cũ không ghi đè tài khoản mới.
     */
    fun onUserResolved(userId: String)
}
