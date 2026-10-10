package com.waka.comic.core.network

import com.waka.comic.core.auth.AuthProvider
import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.SessionStorage
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/**
 * Xử lý HTTP 401 của API: refresh token qua Auth Server rồi gửi lại request đúng một lần (PBI-04).
 *
 * - Chỉ xử lý request đã mang Bearer (API công khai trả 401 thì để nguyên).
 * - [Mutex] bảo đảm chỉ 1 lần refresh khi nhiều request song song cùng nhận 401: request đến sau thấy
 *   access token trong storage đã khác token nó đã dùng → gửi lại với token mới, không refresh nữa.
 * - Refresh bị từ chối dứt khoát ([AppError.SessionExpired]) → [SessionManager.expire] rồi trả null (caller nhận 401).
 * - Refresh lỗi mạng/timeout/5xx hoặc không lưu được token mới → ném [IOException]: request thất bại như lỗi mạng,
 *   KHÔNG expire, giữ nguyên token (PBI-04: "lỗi mạng → giữ Logged In"), không bị nhầm với 401 "phiên đã chết".
 * - Authenticator này chỉ gắn vào client của API; token endpoint dùng client riêng nên không thể lặp vô hạn.
 * - `runBlocking` là bắt buộc vì [Authenticator] của OkHttp là API đồng bộ (ngoại lệ duy nhất cho phép).
 *
 * [SessionManager] được inject qua [Lazy] để phá vòng
 * OkHttpClient → Authenticator → SessionManager → Repository → AuthApi → OkHttpClient.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionStorage: SessionStorage,
    private val authProvider: AuthProvider,
    private val sessionManager: Lazy<SessionManager>,
) : Authenticator {

    private val refreshMutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.attemptCount() >= MAX_ATTEMPTS) return null // đã retry rồi vẫn 401
        val usedAccessToken = response.request.header(HEADER_AUTHORIZATION)
            ?.removePrefix(BEARER_PREFIX)?.trim() ?: return null

        return runBlocking {
            refreshMutex.withLock { refreshOrReuse(response.request, usedAccessToken) }
        }
    }

    private suspend fun refreshOrReuse(request: Request, usedAccessToken: String): Request? {
        val current = sessionStorage.getTokens() ?: return null // đã logout/expire trong lúc chờ

        // Có request khác vừa refresh xong → dùng token mới, không refresh lần nữa.
        if (current.accessToken != usedAccessToken) return request.withAccessToken(current.accessToken)

        return when (val result = authProvider.refresh(current.refreshToken)) {
            is Resource.Success -> try {
                sessionStorage.saveTokens(result.data)
                request.withAccessToken(result.data.accessToken)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw IOException("Could not persist refreshed tokens", e) // không dùng token chưa lưu, không expire
            }
            is Resource.Error -> {
                if (result.error != AppError.SessionExpired) throw IOException("Token refresh failed: ${result.error::class.simpleName}")
                sessionManager.get().expire()
                null
            }
        }
    }

    private fun Response.attemptCount(): Int {
        var count = 1
        var prior = priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    private companion object {
        const val MAX_ATTEMPTS = 2
    }
}
