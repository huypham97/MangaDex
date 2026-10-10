package com.waka.comic.core.network

import com.waka.comic.core.session.AuthTokens
import com.waka.comic.core.session.SessionManager
import com.waka.comic.testutil.FakeSessionStorage
import com.waka.comic.testutil.TestApi
import com.waka.comic.testutil.TestNetwork
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import dagger.Lazy as DaggerLazy

class TokenAuthenticatorTest {

    private lateinit var server: MockWebServer
    private lateinit var storage: FakeSessionStorage
    private lateinit var api: TestApi
    private val sessionManager = mockk<SessionManager>(relaxed = true)

    private val refreshOk = """{"access_token":"a2","refresh_token":"r2","expires_in":900}"""

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
        storage = FakeSessionStorage(AuthTokens("a1", "r1"), preloaded = true)
        api = TestNetwork.create(server.url("/"), storage, DaggerLazy { sessionManager }).testApi
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun protectedCode(): Int = runBlocking { api.protectedCall().code() }

    @Test
    fun `no 401 means no refresh`() {
        server.enqueue(MockResponse().setResponseCode(200))

        assertEquals(200, protectedCode())

        assertEquals(1, server.requestCount)
        assertEquals("Bearer a1", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `401 then refresh ok retries once with the new token and stores the rotated pair`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setBody(refreshOk))
        server.enqueue(MockResponse().setResponseCode(200))

        assertEquals(200, protectedCode())

        val original = server.takeRequest()
        val refresh = server.takeRequest()
        val retry = server.takeRequest()
        assertEquals("Bearer a1", original.getHeader("Authorization"))
        assertEquals("/auth/token", refresh.path)
        assertTrue(refresh.getHeader("Content-Type").orEmpty().startsWith("application/x-www-form-urlencoded"))
        val form = refresh.body.readUtf8()
        assertTrue(form.contains("grant_type=refresh_token"))
        assertTrue(form.contains("refresh_token=r1"))
        assertEquals(null, refresh.getHeader("Authorization"))
        assertEquals("Bearer a2", retry.getHeader("Authorization"))
        assertEquals(AuthTokens("a2", "r2"), storage.getTokens())
        coVerify(exactly = 0) { sessionManager.expire() }
    }

    @Test
    fun `refresh response without a new refresh token keeps the old one`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setBody("""{"access_token":"a2"}"""))
        server.enqueue(MockResponse().setResponseCode(200))

        assertEquals(200, protectedCode())

        assertEquals(AuthTokens("a2", "r1"), storage.getTokens())
    }

    @Test
    fun `still 401 after the retry stops without another refresh`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setBody(refreshOk))
        server.enqueue(MockResponse().setResponseCode(401))

        assertEquals(401, protectedCode())

        assertEquals(3, server.requestCount) // gốc + refresh + retry, không lặp thêm
    }

    @Test
    fun `refresh rejected with invalid_grant expires the session`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(400).setBody("""{"error":"invalid_grant"}"""))

        assertEquals(401, protectedCode())

        coVerify(exactly = 1) { sessionManager.expire() }
    }

    @Test
    fun `refresh 401 and 403 also expire the session`() {
        for (code in listOf(401, 403)) {
            server.enqueue(MockResponse().setResponseCode(401))
            server.enqueue(MockResponse().setResponseCode(code))
            assertEquals(401, protectedCode())
        }

        coVerify(exactly = 2) { sessionManager.expire() }
    }

    @Test
    fun `refresh 5xx does not expire and keeps the tokens`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(503))

        assertThrows(IOException::class.java) { protectedCode() }

        coVerify(exactly = 0) { sessionManager.expire() }
        assertEquals(AuthTokens("a1", "r1"), storage.getTokens())
    }

    @Test
    fun `refresh with a network failure does not expire`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setSocketPolicy(okhttp3.mockwebserver.SocketPolicy.DISCONNECT_AT_START))

        assertThrows(IOException::class.java) { protectedCode() }

        coVerify(exactly = 0) { sessionManager.expire() }
        assertEquals(AuthTokens("a1", "r1"), storage.getTokens())
    }

    @Test
    fun `401 on a public endpoint is not refreshed`() {
        server.enqueue(MockResponse().setResponseCode(401))

        val code = runBlocking { api.publicCall().code() }

        assertEquals(401, code)
        assertEquals(1, server.requestCount)
        coVerify(exactly = 0) { sessionManager.expire() }
    }

    @Test
    fun `ten parallel 401 requests trigger exactly one refresh`() {
        val refreshCount = AtomicInteger()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when {
                request.path == "/auth/token" -> {
                    refreshCount.incrementAndGet()
                    Thread.sleep(200) // giữ khoá đủ lâu để các request còn lại xếp hàng chờ
                    MockResponse().setBody(refreshOk)
                }
                request.getHeader("Authorization") == "Bearer a2" -> MockResponse().setResponseCode(200)
                else -> MockResponse().setResponseCode(401)
            }
        }

        val pool = Executors.newFixedThreadPool(10)
        try {
            val start = CountDownLatch(1)
            val futures = (1..10).map {
                pool.submit<Int> {
                    start.await()
                    protectedCode()
                }
            }
            start.countDown()
            val codes = futures.map { it.get(30, TimeUnit.SECONDS) }

            assertEquals(List(10) { 200 }, codes)
            assertEquals(1, refreshCount.get())
            assertEquals(AuthTokens("a2", "r2"), storage.getTokens())
        } finally {
            pool.shutdownNow()
        }
    }
}
