package com.waka.comic.core.common

/**
 * Lỗi đã được chuẩn hoá cho toàn app (Pure Kotlin). Thông điệp hiển thị ưu tiên lấy từ
 * `errors[]` do server trả về ([serverMessage]); app không tự đặt mã lỗi/message cho API.
 */
sealed interface AppError {
    /** Không có kết nối / lỗi IO. */
    data object Network : AppError

    /** Quá thời gian chờ. */
    data object Timeout : AppError

    /** Dữ liệu nhập không hợp lệ (chặn ở client, chưa gọi API). */
    data object InvalidInput : AppError

    /** Auth Server từ chối đăng nhập: sai username/password (hoặc tài khoản không phải chủ của client). */
    data object InvalidCredentials : AppError

    /** `client_id`/`client_secret` thiếu hoặc bị Auth Server từ chối: lỗi cấu hình ứng dụng, không phải lỗi người dùng. */
    data object ClientConfig : AppError

    /** Refresh token bị từ chối dứt khoát: phiên đăng nhập đã hết hạn. */
    data object SessionExpired : AppError

    /** HTTP 401 của API (sau khi đã thử refresh) hoặc gọi API cần token khi chưa đăng nhập. */
    data class Unauthorized(val errors: List<ApiErrorItem> = emptyList()) : AppError

    /** HTTP lỗi khác (400, 403, 404, 5xx...). */
    data class Http(val code: Int, val errors: List<ApiErrorItem> = emptyList()) : AppError

    data class Unknown(val cause: Throwable? = null) : AppError
}

/** Một phần tử của `errors[]` trong response lỗi MangaDex. */
data class ApiErrorItem(
    val id: String?,
    val status: Int?,
    val title: String?,
    val detail: String?,
)

/** `detail` (ưu tiên) hoặc `title` của lỗi đầu tiên mà server trả về; null nếu không có. */
val AppError.serverMessage: String?
    get() {
        val items = when (this) {
            is AppError.Unauthorized -> errors
            is AppError.Http -> errors
            else -> emptyList()
        }
        return items.firstNotNullOfOrNull { item ->
            item.detail?.takeIf { it.isNotBlank() } ?: item.title?.takeIf { it.isNotBlank() }
        }
    }
