package com.waka.comic.feature.auth.presentation.login

import androidx.compose.runtime.Immutable
import com.waka.comic.core.common.AppError
import com.waka.comic.feature.auth.domain.usecase.LoginFieldError

/**
 * State của màn Login.
 * - [fieldError]: lỗi nhập liệu (hiện ngay khi gõ, theo ảnh UI, hoặc khi bấm Đăng nhập).
 * - [submitError]: lỗi từ API/mạng sau khi gửi. Màn chỉ hiển thị một thông báo tại một thời điểm.
 */
@Immutable
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val fieldError: LoginFieldError? = null,
    val submitError: AppError? = null,
) {
    /** Ảnh UI: nút chỉ "sáng" khi đã nhập tên đăng nhập. [CẦN CHỐT: điều kiện enable chính xác.] */
    val canSubmit: Boolean get() = username.isNotBlank() && !isSubmitting
}

/** Sự kiện một lần từ ViewModel sang UI. */
sealed interface LoginEvent {
    data object Success : LoginEvent
}
