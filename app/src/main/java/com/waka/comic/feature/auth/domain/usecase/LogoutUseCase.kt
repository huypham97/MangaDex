package com.waka.comic.feature.auth.domain.usecase

import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.SessionManager
import javax.inject.Inject

/**
 * Đăng xuất: xoá token + dữ liệu local, luôn thành công (D8); không có API logout cần chờ (PBI-07 v6).
 *
 * Lưu ý: hiện use case này chỉ chuyển tiếp [SessionManager.logout] – gần với "use case
 * mỏng" mà quy ước dự án muốn tránh. Giữ lại vì mục 7 của yêu cầu liệt kê file này.
 * [CẦN CHỐT: bỏ file và để ProfileViewModel gọi thẳng SessionManager.logout()?]
 */
class LogoutUseCase @Inject constructor(
    private val sessionManager: SessionManager,
) {
    suspend operator fun invoke(): Resource<Unit> = sessionManager.logout()
}
