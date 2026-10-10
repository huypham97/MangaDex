package com.waka.comic.core.auth

import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.AuthTokens

/**
 * Cách app đổi thông tin đăng nhập lấy token (ARCHITECTURE D4). Hiện chỉ có
 * [PasswordGrantAuthProvider]; interface giữ chỗ để thay bằng Authorization Code + PKCE (P3)
 * mà không đổi `SessionManager`/`TokenAuthenticator`.
 * [CẦN CHỐT: quy tắc "abstraction cần ≥2 nơi dùng" – interface này theo ARCHITECTURE nhưng chỉ có 1 cài đặt.]
 */
interface AuthProvider {
    /** Đăng nhập. Lỗi: `InvalidCredentials`, `ClientConfig`, `Network`, `Timeout`, `Http`... Không ném exception. */
    suspend fun login(username: String, password: String): Resource<AuthTokens>

    /**
     * Làm mới token. Bị từ chối dứt khoát (400/401/403) → `AppError.SessionExpired`;
     * lỗi mạng/5xx → lỗi tương ứng (người gọi KHÔNG được xoá phiên). Không ném exception.
     */
    suspend fun refresh(refreshToken: String): Resource<AuthTokens>
}
