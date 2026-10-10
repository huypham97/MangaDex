package com.waka.comic.testutil

import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.RecordedRequest
import java.util.Collections
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * MangaDex giả (MockWebServer) có trạng thái: token endpoint OAuth (`/auth/token`, form-urlencoded),
 * `/user/me` và `/protected` (cần Bearer). Access token hợp lệ nằm trong [validSessions]; refresh token hợp lệ là
 * [validRefresh]. Mỗi lần refresh thành công, mọi access token cũ bị vô hiệu và cặp mới được phát (xoay vòng).
 */
class FakeMangaDex : Dispatcher() {

    val validSessions: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    @Volatile
    var validRefresh: String? = null

    /** Nếu set, grant `refresh_token` luôn trả mã này (400/401/403/503...). */
    @Volatile
    var refreshOverrideCode: Int? = null

    @Volatile
    var refreshDelayMs: Long = 0

    val refreshCount = AtomicInteger()
    val requests = CopyOnWriteArrayList<RecordedRequest>()

    private val sequence = AtomicInteger(1)

    /** Đặt sẵn một phiên hợp lệ (mô phỏng người dùng đã đăng nhập từ trước). */
    fun seed(session: String, refresh: String) {
        validSessions += session
        validRefresh = refresh
    }

    fun requestsTo(path: String): List<RecordedRequest> = requests.filter { it.path == path }

    override fun dispatch(request: RecordedRequest): MockResponse {
        requests += request
        val bearer = request.getHeader("Authorization")?.removePrefix("Bearer ")
        val authed = bearer != null && bearer in validSessions

        return when (request.path) {
            "/auth/token" -> token(request.body.clone().readUtf8())
            "/user/me" -> if (authed) json(200, USER_JSON) else error401()
            "/protected" -> if (authed) json(200, """{"result":"ok"}""") else error401()
            else -> MockResponse().setResponseCode(404)
        }
    }

    private fun token(body: String): MockResponse = when {
        "client_id=$CLIENT_ID" !in body || "client_secret=$CLIENT_SECRET" !in body ->
            oauthError(401, "invalid_client", "Invalid client credentials")
        "grant_type=password" in body ->
            if ("password=$PASSWORD" in body) issueTokens() else oauthError(401, "invalid_grant", "Invalid user credentials")
        "grant_type=refresh_token" in body -> {
            refreshCount.incrementAndGet()
            val override = refreshOverrideCode
            val response = when {
                override != null -> oauthError(override, "invalid_grant", "Token is not active")
                validRefresh != null && "refresh_token=$validRefresh" in body -> {
                    validSessions.clear()
                    issueTokens()
                }
                else -> oauthError(400, "invalid_grant", "Invalid refresh token")
            }
            if (refreshDelayMs > 0) response.setBodyDelay(refreshDelayMs, TimeUnit.MILLISECONDS)
            response
        }
        else -> oauthError(400, "unsupported_grant_type", "Unsupported grant type")
    }

    private fun issueTokens(): MockResponse {
        val n = sequence.getAndIncrement()
        val session = "access-$n"
        val refresh = "refresh-$n"
        validSessions += session
        validRefresh = refresh
        return json(200, """{"access_token":"$session","refresh_token":"$refresh","expires_in":900,"token_type":"Bearer"}""")
    }

    private fun json(code: Int, body: String) = MockResponse()
        .setResponseCode(code)
        .setHeader("Content-Type", "application/json")
        .setBody(body)

    private fun oauthError(code: Int, error: String, description: String) =
        json(code, """{"error":"$error","error_description":"$description"}""")

    private fun error401() = json(
        401,
        """{"result":"error","errors":[{"id":"e-401","status":401,"title":"unauthorized","detail":"unauthorized"}]}""",
    )

    companion object {
        const val USER_ID = "user-id-1"
        const val USERNAME = "huy"
        const val PASSWORD = "password123"
        const val CLIENT_ID = "test-client"
        const val CLIENT_SECRET = "test-secret"
        private const val USER_JSON =
            """{"result":"ok","response":"entity","data":{"id":"$USER_ID","type":"user","attributes":{"username":"$USERNAME","roles":["ROLE_USER"],"version":1}}}"""
    }
}
