package com.waka.comic.core.common

/**
 * Kết quả của một thao tác có thể thất bại. Repository trả về kiểu này thay vì ném exception,
 * để tầng UI không phải `try/catch` (đúng pattern CleanDemo, đã bỏ `Loading` vì trạng thái
 * loading thuộc về [UiState]).
 */
sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val error: AppError) : Resource<Nothing>
}

/** Biến đổi dữ liệu khi thành công, giữ nguyên lỗi. */
inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> = when (this) {
    is Resource.Success -> Resource.Success(transform(data))
    is Resource.Error -> this
}
