package com.waka.comic.feature.auth.domain.usecase

import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.SessionManager
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Lấy thông tin tài khoản (`GET /user/me`) và đồng bộ `userId` vào trạng thái đăng nhập nếu đang
 * `LoggedIn(null)` (D12). Dùng chung cho màn Cá nhân và bước khôi phục phiên khi mở app.
 */
class GetProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) {
    suspend operator fun invoke(): Resource<UserProfile> =
        authRepository.getMe().also { result ->
            if (result is Resource.Success) sessionManager.onUserResolved(result.data.id)
        }
}
