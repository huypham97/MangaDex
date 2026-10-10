package com.waka.comic.integration

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.network.UnauthorizedRequestException
import com.waka.comic.core.session.AuthState
import com.waka.comic.core.session.AuthTokens
import com.waka.comic.core.session.SessionCleaner
import com.waka.comic.core.session.SessionManager
import com.waka.comic.core.session.SessionManagerImpl
import com.waka.comic.core.session.AuthEvent
import app.cash.turbine.test
import com.waka.comic.feature.auth.data.AuthRepositoryImpl
import com.waka.comic.testutil.FakeMangaDex
import com.waka.comic.testutil.FakeSessionStorage
import com.waka.comic.testutil.TestNetwork
import dagger.Lazy
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Ghép thật: Retrofit + AuthInterceptor + TokenAuthenticator + AuthRepositoryImpl + SessionManagerImpl,
 * chỉ thay MangaDex bằng [FakeMangaDex] (MockWebServer) và storage bằng bản trong bộ nhớ.
 */
class AuthFlowIntegrationTest {

    private class Rig(diskTokens: AuthTokens? = null) {
        val fake = FakeMangaDex()
        val server = MockWebServer().apply {
            dispatcher = fake
            start()
        }
        val storage = FakeSessionStorage(diskTokens)
        val cleanCount = AtomicInteger()
        private val cleaner = object : SessionCleaner {
            override suspend fun clear() {
                cleanCount.incrementAndGet()
                storage.clear()
            }
        }
        lateinit var manager: SessionManager

        private val stack = TestNetwork.create(server.url("/"), storage, Lazy<SessionManager> { manager })

        init {
            manager = SessionManagerImpl(storage, cleaner, AuthRepositoryImpl(stack.provider, stack.authApi))
        }

        /** Gọi API cần Bearer, trả mã HTTP (401 cuối cùng nếu refresh thất bại). */
        fun callProtected(): Int = runBlocking { stack.testApi.protectedCall().code() }
    }

    private val rigs = mutableListOf<Rig>()
    private fun rig(diskTokens: AuthTokens? = null) = Rig(diskTokens).also { rigs += it }

    @After
    fun tearDown() {
        rigs.forEach { it.server.shutdown() }
    }

    @Test
    fun `full login flow sends a password grant, stores tokens, calls user me with Bearer and ends LoggedIn`() = runBlocking {
        val r = rig()
        r.manager.init()

        val result = r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedIn(FakeMangaDex.USER_ID), r.manager.authState.value)
        val loginReq = r.fake.requestsTo("/auth/token").single()
        assertTrue(loginReq.getHeader("Content-Type").orEmpty().startsWith("application/x-www-form-urlencoded"))
        assertNull(loginReq.getHeader("Authorization"))
        val form = loginReq.body.clone().readUtf8()
        assertTrue(form.contains("grant_type=password"))
        assertTrue(form.contains("username=huy"))
        val meReq = r.fake.requestsTo("/user/me").single()
        assertEquals("Bearer ${r.storage.getTokens()?.accessToken}", meReq.getHeader("Authorization"))
    }

    @Test
    fun `wrong password fails with InvalidCredentials and stays logged out`() = runBlocking {
        val r = rig()
        r.manager.init()

        val result = r.manager.login(FakeMangaDex.USERNAME, "wrong-password")

        assertEquals(Resource.Error(AppError.InvalidCredentials), result)
        assertEquals(AuthState.LoggedOut, r.manager.authState.value)
        assertNull(r.storage.getTokens())
        assertEquals(0, r.fake.refreshCount.get())
    }

    @Test
    fun `login then authenticated call then logout makes no logout request and cleans up`() = runBlocking {
        val r = rig()
        r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)
        assertEquals(200, r.callProtected())
        val requestsBefore = r.server.requestCount

        val result = r.manager.logout()

        assertEquals(Resource.Success(Unit), result)
        assertEquals(AuthState.LoggedOut, r.manager.authState.value)
        assertEquals(requestsBefore, r.server.requestCount) // PBI-07 v6: không có API logout
        assertEquals(1, r.cleanCount.get())
        assertNull(r.storage.getTokens())
    }

    @Test
    fun `after logout a protected call fails locally without reaching the server`() = runBlocking {
        val r = rig()
        r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)
        r.manager.logout()
        val requestsBefore = r.server.requestCount

        val failed = runCatching { r.callProtected() }.exceptionOrNull()

        assertTrue(failed is UnauthorizedRequestException)
        assertEquals(requestsBefore, r.server.requestCount)
    }

    @Test
    fun `expired access token triggers refresh, retry succeeds and user stays logged in`() = runBlocking {
        val r = rig()
        r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)
        val first = r.storage.getTokens()
        r.fake.validSessions.clear() // access token hết hạn (15 phút)

        assertEquals(200, r.callProtected())

        assertEquals(1, r.fake.refreshCount.get())
        assertTrue(r.storage.getTokens()?.accessToken != first?.accessToken)
        assertTrue(r.storage.getTokens()?.refreshToken != first?.refreshToken) // refresh token xoay vòng được lưu
        assertTrue(r.manager.authState.value is AuthState.LoggedIn)
    }

    @Test
    fun `refresh rejected logs the user out, cleans up and emits SessionExpired`() = runBlocking {
        val r = rig()
        r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)
        r.fake.validSessions.clear()
        r.fake.refreshOverrideCode = 400

        r.manager.authEvents.test {
            assertEquals(401, r.callProtected())
            assertEquals(AuthEvent.SessionExpired, awaitItem())
        }

        assertEquals(AuthState.LoggedOut, r.manager.authState.value)
        assertEquals(1, r.cleanCount.get())
        assertNull(r.storage.getTokens())
    }

    @Test
    fun `refresh server error keeps the session`() = runBlocking {
        val r = rig()
        r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD)
        r.fake.validSessions.clear()
        r.fake.refreshOverrideCode = 503
        val tokens = r.storage.getTokens()

        val failed = runCatching { r.callProtected() }.exceptionOrNull()

        assertTrue(failed is IOException)
        assertEquals(tokens, r.storage.getTokens())
        assertTrue(r.manager.authState.value is AuthState.LoggedIn)
        assertEquals(0, r.cleanCount.get())
    }

    @Test
    fun `concurrent 401s cause a single refresh`() {
        val r = rig()
        runBlocking { r.manager.login(FakeMangaDex.USERNAME, FakeMangaDex.PASSWORD) }
        r.fake.validSessions.clear()
        r.fake.refreshDelayMs = 200
        val pool = Executors.newFixedThreadPool(10)
        val start = CountDownLatch(1)
        try {
            val futures = (1..10).map {
                pool.submit<Int> {
                    start.await()
                    r.callProtected()
                }
            }
            start.countDown()
            val codes = futures.map { it.get(15, TimeUnit.SECONDS) }

            assertEquals(List(10) { 200 }, codes)
            assertEquals(1, r.fake.refreshCount.get())
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `cold start with a valid stored token becomes LoggedIn via user me`() = runBlocking {
        val r = rig(diskTokens = AuthTokens("cold-access", "cold-refresh"))
        r.fake.seed("cold-access", "cold-refresh")

        r.manager.init()

        assertEquals(AuthState.LoggedIn(FakeMangaDex.USER_ID), r.manager.authState.value)
        assertEquals("Bearer cold-access", r.fake.requestsTo("/user/me").single().getHeader("Authorization"))
        assertEquals(0, r.fake.refreshCount.get())
    }

    @Test
    fun `cold start with an expired access token refreshes transparently`() = runBlocking {
        val r = rig(diskTokens = AuthTokens("stale-access", "cold-refresh"))
        r.fake.validRefresh = "cold-refresh" // access cũ không hợp lệ nhưng refresh token còn dùng được

        r.manager.init()

        assertEquals(AuthState.LoggedIn(FakeMangaDex.USER_ID), r.manager.authState.value)
        assertEquals(1, r.fake.refreshCount.get())
    }

    @Test
    fun `cold start with a dead refresh token ends LoggedOut and cleans up`() = runBlocking {
        val r = rig(diskTokens = AuthTokens("stale-access", "dead-refresh"))
        r.fake.validRefresh = "another-refresh"

        r.manager.init()

        assertEquals(AuthState.LoggedOut, r.manager.authState.value)
        assertTrue(r.cleanCount.get() >= 1)
        assertNull(r.storage.getTokens())
    }

    @Test
    fun `cold start with no token is LoggedOut without any request`() = runBlocking {
        val r = rig()

        r.manager.init()

        assertEquals(AuthState.LoggedOut, r.manager.authState.value)
        assertEquals(0, r.server.requestCount)
    }
}
