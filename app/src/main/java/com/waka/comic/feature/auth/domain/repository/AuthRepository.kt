package com.waka.comic.feature.auth.domain.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.AuthTokens
import com.waka.comic.feature.auth.domain.model.UserProfile

/**
 * Truy cập xác thực. Không lưu token và không giữ trạng thái: việc đó thuộc `SessionManager`.
 * (Refresh token do `TokenAuthenticator` gọi thẳng `AuthProvider`, không qua đây.)
 */
interface AuthRepository {
    /** Đăng nhập qua Auth Server (OAuth password grant). */
    suspend fun login(username: String, password: String): Resource<AuthTokens>

    /** `GET /user/me` (cần Bearer). */
    suspend fun getMe(): Resource<UserProfile>
}
