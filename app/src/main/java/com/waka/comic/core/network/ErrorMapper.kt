package com.waka.comic.core.network

import com.waka.comic.core.common.ApiErrorItem
import com.waka.comic.core.common.AppError
import com.waka.comic.core.network.dto.ApiErrorResponseDto
import com.waka.comic.core.network.dto.OAuthErrorDto
import retrofit2.HttpException
import java.io.InterruptedIOException
import java.io.IOException

/**
 * Chuyển [Throwable] của tầng mạng thành [AppError]:
 * - [HttpException]: 401 → [AppError.Unauthorized], còn lại → [AppError.Http]; đọc `errors[]` từ body.
 * - [InterruptedIOException] (gồm `SocketTimeoutException`) → [AppError.Timeout].
 * - [UnauthorizedRequestException] (cần token nhưng chưa đăng nhập) → [AppError.Unauthorized].
 * - [IOException] khác → [AppError.Network].
 *
 * [mapOAuth] dành cho lỗi của Auth Server (định dạng OAuth `error`/`error_description`, khác `errors[]`).
 */
object ErrorMapper {

    fun map(throwable: Throwable): AppError = when (throwable) {
        is HttpException -> mapHttp(throwable)
        is UnauthorizedRequestException -> AppError.Unauthorized()
        is InterruptedIOException -> AppError.Timeout
        is IOException -> AppError.Network
        else -> AppError.Unknown(throwable)
    }

    /**
     * Lỗi của token endpoint. `invalid_grant` → [AppError.InvalidCredentials]; `invalid_client`/
     * `unauthorized_client` → [AppError.ClientConfig]. Lỗi lạ giữ `error_description` để hiển thị.
     * Mã HTTP/giá trị `error` cụ thể của server chưa có tài liệu → [CẦN CHỐT].
     */
    fun mapOAuth(throwable: Throwable): AppError {
        if (throwable !is HttpException) return map(throwable)
        val body = parseOAuthError(throwable)
        return when {
            body?.error in CLIENT_ERRORS -> AppError.ClientConfig
            body?.error == ERROR_INVALID_GRANT -> AppError.InvalidCredentials
            !body?.errorDescription.isNullOrBlank() ->
                AppError.Http(throwable.code(), listOf(ApiErrorItem(null, throwable.code(), body?.error, body?.errorDescription)))
            throwable.code() == HTTP_UNAUTHORIZED -> AppError.InvalidCredentials
            else -> AppError.Http(throwable.code())
        }
    }

    private fun parseOAuthError(e: HttpException): OAuthErrorDto? = try {
        val body = e.response()?.errorBody()?.string().orEmpty()
        if (body.isBlank()) null else WakaJson.decodeFromString<OAuthErrorDto>(body)
    } catch (e: Exception) {
        null
    }

    private fun mapHttp(e: HttpException): AppError {
        val errors = parseErrors(e)
        return if (e.code() == HTTP_UNAUTHORIZED) AppError.Unauthorized(errors) else AppError.Http(e.code(), errors)
    }

    private fun parseErrors(e: HttpException): List<ApiErrorItem> = try {
        val body = e.response()?.errorBody()?.string().orEmpty()
        if (body.isBlank()) {
            emptyList()
        } else {
            WakaJson.decodeFromString<ApiErrorResponseDto>(body).errors.map {
                ApiErrorItem(id = it.id, status = it.status, title = it.title, detail = it.detail)
            }
        }
    } catch (e: Exception) {
        emptyList() // body không phải JSON chuẩn → vẫn trả về lỗi HTTP, chỉ thiếu message
    }

    private const val HTTP_UNAUTHORIZED = 401
    private const val ERROR_INVALID_GRANT = "invalid_grant"
    private val CLIENT_ERRORS = setOf("invalid_client", "unauthorized_client")
}
