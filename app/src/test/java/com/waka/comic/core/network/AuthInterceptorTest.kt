package com.waka.comic.core.network

import com.waka.comic.core.session.AuthTokens
import com.waka.comic.testutil.FakeSessionStorage
import com.waka.comic.testutil.TestApi
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException

class AuthInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun api(storage: FakeSessionStorage, apiHost: String = server.hostName): TestApi {
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(storage, apiHost)).build()
        return Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(client)
            .addConverterFactory(WakaJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TestApi::class.java)
    }

    private fun callProtected(storage: FakeSessionStorage, apiHost: String = server.hostName): RecordedRequest {
        server.enqueue(MockResponse().setResponseCode(200))
        runBlocking { api(storage, apiHost).protectedCall() }
        return server.takeRequest()
    }

    private val loggedIn get() = FakeSessionStorage(AuthTokens("a1", "r1"), preloaded = true)

    @Test
    fun `adds bearer header to RequiresAuth endpoint when logged in`() {
        assertEquals("Bearer a1", callProtected(loggedIn).getHeader("Authorization"))
    }

    @Test
    fun `does not add header to public endpoint even when logged in`() {
        server.enqueue(MockResponse().setResponseCode(200))

        runBlocking { api(loggedIn).publicCall() }

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `RequiresAuth while logged out fails without calling the network`() {
        assertThrows(UnauthorizedRequestException::class.java) {
            runBlocking { api(FakeSessionStorage()).protectedCall() }
        }

        assertEquals(0, server.requestCount)
    }

    @Test
    fun `never sends the token to another host`() {
        val request = callProtected(loggedIn, apiHost = "api.example.invalid")

        assertNull(request.getHeader("Authorization"))
    }

    @Test
    fun `unauthorized request exception is an IOException so callers see a normal failure`() {
        assertEquals(true, UnauthorizedRequestException() is IOException)
    }
}
