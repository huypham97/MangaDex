package com.waka.comic.core.auth

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.network.WakaJson
import com.waka.comic.core.session.AuthTokens
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class PasswordGrantAuthProviderTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer().apply { start() }
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun provider(config: ClientConfig = ClientConfig("cid", "csecret")): PasswordGrantAuthProvider {
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(OkHttpClient())
            .addConverterFactory(WakaJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthServerApi::class.java)
        return PasswordGrantAuthProvider(api, config)
    }

    @Test
    fun `login sends a form-urlencoded password grant and returns the tokens`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"access_token":"a1","refresh_token":"r1","expires_in":900,"scope":"x"}"""))

        val result = provider().login("huy", "p@ss word&=")

        assertEquals(Resource.Success(AuthTokens("a1", "r1")), result)
        val request = server.takeRequest()
        assertEquals("POST", request.method)
        assertEquals("/token", request.path)
        assertTrue(request.getHeader("Content-Type").orEmpty().startsWith("application/x-www-form-urlencoded"))
        val body = request.body.readUtf8()
        assertTrue(body.contains("grant_type=password"))
        assertTrue(body.contains("client_id=cid"))
        assertTrue(body.contains("client_secret=csecret"))
        assertTrue(body.contains("username=huy"))
        assertTrue(body.contains("password=p%40ss%20word%26%3D")) // ký tự đặc biệt được mã hoá đúng
    }

    @Test
    fun `wrong password maps to InvalidCredentials`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":"invalid_grant","error_description":"Invalid user credentials"}"""))

        assertEquals(Resource.Error(AppError.InvalidCredentials), provider().login("huy", "x"))
    }

    @Test
    fun `bad client credentials map to ClientConfig`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401).setBody("""{"error":"invalid_client"}"""))

        assertEquals(Resource.Error(AppError.ClientConfig), provider().login("huy", "x"))
    }

    @Test
    fun `missing client config fails without calling the network`() = runBlocking {
        val result = provider(ClientConfig("", "")).login("huy", "x")

        assertEquals(Resource.Error(AppError.ClientConfig), result)
        assertEquals(0, server.requestCount)
    }

    @Test
    fun `server error and network failure are reported`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503))
        assertEquals(Resource.Error(AppError.Http(503)), provider().login("huy", "x"))

        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertEquals(Resource.Error(AppError.Network), provider().login("huy", "x"))
    }

    @Test
    fun `login response without refresh token is an error and nothing is returned`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"access_token":"a1"}"""))

        val result = provider().login("huy", "x")

        assertTrue((result as Resource.Error).error is AppError.Unknown)
    }

    @Test
    fun `refresh rotates the refresh token when the server returns a new one`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"access_token":"a2","refresh_token":"r2"}"""))

        assertEquals(Resource.Success(AuthTokens("a2", "r2")), provider().refresh("r1"))
        assertTrue(server.takeRequest().body.readUtf8().contains("grant_type=refresh_token"))
    }

    @Test
    fun `refresh keeps the old refresh token when the server does not return one`() = runBlocking {
        server.enqueue(MockResponse().setBody("""{"access_token":"a2"}"""))

        assertEquals(Resource.Success(AuthTokens("a2", "r1")), provider().refresh("r1"))
    }

    @Test
    fun `refresh 400 401 403 mean the session is expired but 5xx does not`() = runBlocking {
        for (code in listOf(400, 401, 403)) {
            server.enqueue(MockResponse().setResponseCode(code))
            assertEquals(Resource.Error(AppError.SessionExpired), provider().refresh("r1"))
        }

        server.enqueue(MockResponse().setResponseCode(503))
        val result = provider().refresh("r1")
        assertFalse((result as Resource.Error).error == AppError.SessionExpired)
    }
}
