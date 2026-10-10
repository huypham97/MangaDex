package com.waka.comic.core.network

import com.waka.comic.core.session.SessionStorage
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import retrofit2.Invocation
import java.io.IOException

/**
 * Gắn `Authorization: Bearer <access_token>` khi và chỉ khi:
 *  (a) request tới đúng host API ([apiHost]) – không bao giờ gửi token tới `*.mangadex.network`,
 *      `uploads.mangadex.org` hay host khác;
 *  (b) method Retrofit được đánh dấu [RequiresAuth].
 * Nếu cần token mà đang Logged Out → ném [UnauthorizedRequestException], KHÔNG gọi mạng.
 * Token đọc từ cache trong bộ nhớ của [SessionStorage] (không I/O trên mỗi request).
 */
class AuthInterceptor(
    private val sessionStorage: SessionStorage,
    private val apiHost: String,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != apiHost || !request.requiresAuth()) return chain.proceed(request)

        val accessToken = sessionStorage.getTokens()?.accessToken ?: throw UnauthorizedRequestException()
        return chain.proceed(request.withAccessToken(accessToken))
    }
}

/** Request cần token nhưng chưa đăng nhập; được [ErrorMapper] đổi thành `AppError.Unauthorized`. */
class UnauthorizedRequestException : IOException("Authentication required but no access token is available")

internal const val HEADER_AUTHORIZATION = "Authorization"
internal const val BEARER_PREFIX = "Bearer "

internal fun Request.requiresAuth(): Boolean =
    tag(Invocation::class.java)?.method()?.isAnnotationPresent(RequiresAuth::class.java) == true

internal fun Request.withAccessToken(accessToken: String): Request =
    newBuilder().header(HEADER_AUTHORIZATION, "$BEARER_PREFIX$accessToken").build()
