package com.huypq.mangadex.core.common

/**
 * Result of an operation that can fail with a typed [AppError].
 *
 * @param T the type of the value produced on success.
 */
sealed interface AppResult<out T> {
    /** The operation succeeded and produced [data]. */
    data class Success<T>(val data: T) : AppResult<T>

    /** The operation failed with [error]. */
    data class Failure(val error: AppError) : AppResult<Nothing>
}