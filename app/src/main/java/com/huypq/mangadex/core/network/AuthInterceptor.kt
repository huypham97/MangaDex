package com.huypq.mangadex.core.network

import com.huypq.mangadex.core.auth.ClientConfig
import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.core.common.Logger
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adds `Authorization: Bearer <access token>` to requests whose Retrofit method is annotated with
 * [RequiresAuth].
 *
 * Two safety rules apply: the header is only ever sent to the configured API host, and a request
 * that needs auth while signed out fails immediately with a local 401 instead of going to the
 * network.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    private val clientConfig: ClientConfig,
    private val logger: Logger,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (!request.requiresAuth()) {
            return chain.proceed(request)
        }

        // Never leak the token to a host other than the one it belongs to.
        if (request.url.host != clientConfig.apiHost) {
            logger.w(
                TAG,
                "Refusing to attach a token to ${request.url.host}: only ${clientConfig.apiHost} " +
                        "may receive an Authorization header.",
            )
            return chain.proceed(request)
        }

        val tokens = sessionManager.currentTokens()
        if (tokens == null) {
            logger.d(
                TAG,
                "${request.method} ${request.url.encodedPath} requires auth while logged out."
            )
            return unauthorized(request)
        }

        return chain.proceed(
            request.newBuilder()
                .header(AUTHORIZATION_HEADER, BEARER_PREFIX + tokens.accessToken)
                .build(),
        )
    }

    /** Builds a local 401 so callers see the same response shape they would get from the server. */
    private fun unauthorized(request: Request): Response = Response.Builder()
        .request(request)
        .protocol(okhttp3.Protocol.HTTP_1_1)
        .code(HttpURLConnection.HTTP_UNAUTHORIZED)
        .message("Unauthorized")
        .body(ByteArray(0).toResponseBody(null))
        .build()

    private companion object {
        const val TAG = "AuthInterceptor"
    }
}
