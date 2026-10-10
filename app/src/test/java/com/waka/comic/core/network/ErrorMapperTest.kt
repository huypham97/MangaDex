package com.waka.comic.core.network

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.serverMessage
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class ErrorMapperTest {

    private fun httpException(code: Int, body: String): HttpException =
        HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    private val errorBody =
        """{"result":"error","errors":[{"id":"e1","status":401,"title":"unauthorized_http_exception","detail":"Sai thông tin"}]}"""

    @Test
    fun `401 maps to Unauthorized and keeps server errors`() {
        val error = ErrorMapper.map(httpException(401, errorBody))

        assertTrue(error is AppError.Unauthorized)
        assertEquals("Sai thông tin", error.serverMessage)
    }

    @Test
    fun `400 maps to Http with code and title fallback`() {
        val body = """{"result":"error","errors":[{"id":"e2","status":400,"title":"validation_exception"}]}"""
        val error = ErrorMapper.map(httpException(400, body))

        assertTrue(error is AppError.Http)
        assertEquals(400, (error as AppError.Http).code)
        assertEquals("validation_exception", error.serverMessage)
    }

    @Test
    fun `503 with non json body still maps to Http without message`() {
        val error = ErrorMapper.map(httpException(503, "<html>Service Unavailable</html>"))

        assertEquals(AppError.Http(503, emptyList()), error)
        assertNull(error.serverMessage)
    }

    @Test
    fun `io exception maps to Network`() {
        assertEquals(AppError.Network, ErrorMapper.map(IOException("no route")))
    }

    @Test
    fun `socket timeout maps to Timeout`() {
        assertEquals(AppError.Timeout, ErrorMapper.map(SocketTimeoutException("timeout")))
    }

    @Test
    fun `unknown throwable becomes Unknown`() {
        assertTrue(ErrorMapper.map(IllegalStateException("x")) is AppError.Unknown)
    }

    // ---------- Auth Server (OAuth) ----------

    @Test
    fun `oauth invalid_grant maps to InvalidCredentials`() {
        val body = """{"error":"invalid_grant","error_description":"Invalid user credentials"}"""

        assertEquals(AppError.InvalidCredentials, ErrorMapper.mapOAuth(httpException(401, body)))
    }

    @Test
    fun `oauth invalid_client and unauthorized_client map to ClientConfig`() {
        assertEquals(AppError.ClientConfig, ErrorMapper.mapOAuth(httpException(401, """{"error":"invalid_client"}""")))
        assertEquals(AppError.ClientConfig, ErrorMapper.mapOAuth(httpException(400, """{"error":"unauthorized_client"}""")))
    }

    @Test
    fun `oauth unknown error keeps error_description as the message`() {
        val error = ErrorMapper.mapOAuth(httpException(400, """{"error":"weird","error_description":"Tài khoản bị khoá"}"""))

        assertEquals("Tài khoản bị khoá", error.serverMessage)
    }

    @Test
    fun `oauth 401 without a body maps to InvalidCredentials and 503 to Http`() {
        assertEquals(AppError.InvalidCredentials, ErrorMapper.mapOAuth(httpException(401, "")))
        assertEquals(AppError.Http(503), ErrorMapper.mapOAuth(httpException(503, "<html/>")))
    }

    @Test
    fun `oauth network failure maps like any other io error`() {
        assertEquals(AppError.Network, ErrorMapper.mapOAuth(IOException("down")))
    }

    @Test
    fun `request that needs a token while logged out maps to Unauthorized`() {
        assertEquals(AppError.Unauthorized(), ErrorMapper.map(UnauthorizedRequestException()))
    }
}
