package com.waka.comic.core.common

import com.waka.comic.core.network.ErrorMapper
import kotlin.coroutines.cancellation.CancellationException

/**
 * Bọc một lời gọi API (suspend) thành [Resource]. Mọi exception (trừ huỷ coroutine) được
 * [ErrorMapper] chuyển thành [AppError] → repository không phải lặp `try/catch`.
 */
suspend fun <T> safeApiCall(block: suspend () -> T): Resource<T> = try {
    Resource.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Resource.Error(ErrorMapper.map(e))
}
