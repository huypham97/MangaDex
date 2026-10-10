package com.waka.comic.feature.auth.domain.usecase

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.SessionManager
import javax.inject.Inject

/** Lỗi nhập liệu của form Login. */
enum class LoginFieldError {
    UsernameEmpty,
    PasswordEmpty,
}

/** Kết quả validate; mỗi field tối đa một lỗi. */
data class LoginValidation(
    val username: LoginFieldError?,
    val password: LoginFieldError?,
) {
    val isValid: Boolean get() = username == null && password == null
}

/**
 * Validate đầu vào rồi đăng nhập qua [SessionManager].
 *
 * PBI-01 (v6): chỉ yêu cầu username và password KHÔNG để trống; không áp độ dài phía client
 * (các giới hạn 8–1024 / 1–64 thuộc schema `Login` đã deprecated, không còn là nguồn sự thật).
 */
class LoginUseCase @Inject constructor(
    private val sessionManager: SessionManager,
) {

    /** Thuần tuý, không gọi mạng; ViewModel dùng để báo lỗi từng field. */
    fun validate(username: String, password: String): LoginValidation = LoginValidation(
        username = LoginFieldError.UsernameEmpty.takeIf { username.isBlank() },
        password = LoginFieldError.PasswordEmpty.takeIf { password.isEmpty() },
    )

    /** Không gọi API nếu dữ liệu không hợp lệ ([AppError.InvalidInput]). */
    suspend operator fun invoke(username: String, password: String): Resource<Unit> {
        if (!validate(username, password).isValid) return Resource.Error(AppError.InvalidInput)
        // [CẦN CHỐT: trim tên đăng nhập – hiện trim; mật khẩu giữ nguyên, không trim.]
        return sessionManager.login(username.trim(), password)
    }
}
