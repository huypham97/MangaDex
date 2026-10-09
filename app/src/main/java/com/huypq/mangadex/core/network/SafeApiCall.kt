package com.huypq.mangadex.core.network

import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.common.DispatcherProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runs a suspending API call on the IO dispatcher and wraps the outcome in [AppResult].
 * Cancellation is rethrown so structured concurrency keeps working; every other failure is
 * translated by [ErrorMapper].
 */
@Singleton
class SafeApiCall @Inject constructor(
    private val errorMapper: ErrorMapper,
    private val dispatcherProvider: DispatcherProvider,
) {

    suspend operator fun <T> invoke(call: suspend () -> T): AppResult<T> =
        withContext(dispatcherProvider.io) {
            try {
                AppResult.Success(call())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Throwable) {
                AppResult.Failure(errorMapper.toAppError(error))
            }
        }
}