package com.huypq.mangadex.core.network

import com.huypq.mangadex.core.common.AppError
import com.huypq.mangadex.core.common.toAppError
import com.huypq.mangadex.core.network.dto.ErrorResponseDto
import com.huypq.mangadex.core.network.dto.OAuthErrorDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Translates exceptions thrown by Retrofit and OkHttp into typed [AppError]s, reading the response
 * body so the server's own error messages can be shown when they exist.
 */
@Singleton
class ErrorMapper @Inject constructor(
    private val json: Json,
) {

    /** Classifies [throwable], reading the response body when the server sent one. */
    fun toAppError(throwable: Throwable): AppError {
        if (throwable !is HttpException) {
            return throwable.toAppError()
        }

        val status = throwable.code()
        val body = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull().orEmpty()

        parseApiError(body)?.let { details ->
            return if (status == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AppError.Unauthorized
            } else {
                AppError.Http(status, details)
            }
        }

        parseOAuthError(body)?.let { return it.toAppError(status) }

        return if (status == HttpURLConnection.HTTP_UNAUTHORIZED) {
            AppError.Unauthorized
        } else {
            AppError.Http(status)
        }
    }

    /** `errors[]` of the MangaDex API, or `null` when the body is not that shape. */
    private fun parseApiError(body: String): List<String>? {
        if (body.isBlank()) return null
        val decoded =
            runCatching { json.decodeFromString<ErrorResponseDto>(body) }.getOrNull() ?: return null
        if (decoded.errors.isEmpty()) return null
        return decoded.errors.mapNotNull { it.detail ?: it.title }
    }

    /** `error` / `error_description` of the Auth Server, or `null` when the body is another shape. */
    private fun parseOAuthError(body: String): OAuthErrorDto? {
        if (body.isBlank()) return null
        return runCatching { json.decodeFromString<OAuthErrorDto>(body) }.getOrNull()
            ?.takeIf { !it.error.isNullOrBlank() }
    }

    /** Maps OAuth errors from the Auth Server to the matching [AppError]. */
    private fun OAuthErrorDto.toAppError(httpStatus: Int): AppError {
        val detail = errorDescription?.takeIf { it.isNotBlank() }

        return when (error) {
            OAUTH_INVALID_CLIENT,
            OAUTH_UNAUTHORIZED_CLIENT,
            OAUTH_INVALID_REQUEST,
            OAUTH_UNSUPPORTED_GRANT_TYPE,
                -> AppError.ClientConfig(detail)

            OAUTH_INVALID_GRANT -> AppError.InvalidCredentials(detail)

            else -> if (httpStatus == HttpURLConnection.HTTP_UNAUTHORIZED) {
                AppError.Unauthorized
            } else {
                AppError.Http(httpStatus, listOfNotNull(detail))
            }
        }
    }

    private companion object {
        const val OAUTH_INVALID_CLIENT = "invalid_client"
        const val OAUTH_UNAUTHORIZED_CLIENT = "unauthorized_client"
        const val OAUTH_INVALID_REQUEST = "invalid_request"
        const val OAUTH_UNSUPPORTED_GRANT_TYPE = "unsupported_grant_type"
        const val OAUTH_INVALID_GRANT = "invalid_grant"
    }
}