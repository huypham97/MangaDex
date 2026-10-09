package com.huypq.mangadex.core.network

import com.huypq.mangadex.core.auth.AuthProvider
import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.core.common.AppError
import com.huypq.mangadex.core.common.AppResult
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject

/**
 * OkHttp [Authenticator] that automatically intercepts 401 Unauthorized responses,
 * refreshes the expired access token using a refresh token, and retries the failed request.
 *
 * Uses a coroutine [Mutex] to ensure thread-safe token refresh and prevents infinite retry loops.
 */
class TokenAuthenticator @Inject constructor(
    private val sessionManager: SessionManager,
    private val authProvider: AuthProvider,
) : Authenticator {

    /** Serializes refreshes so several concurrent 401s trigger only one token request. */
    private val refreshMutex = Mutex()

    /**
     * Called when a request receives a 401 Unauthorized response.
     * Attempts to refresh the access token and returns a new request with the updated token, or null if refresh fails.
     */
    override fun authenticate(route: Route?, response: Response): Request? {
        // Ensure the request had a bearer token
        val failedAccessToken = response.request.bearerToken() ?: return null

        // Do not attempt to authenticate token refresh requests themselves to avoid loops
        if (response.request.isTokenEndpoint()) return null

        // Limit retry attempts to prevent infinite loops
        if (response.countAttempts() > MAX_ATTEMPTS) return null

        return runBlocking {
            refreshMutex.withLock {
                val stored = sessionManager.currentTokens() ?: return@withLock null

                // If another thread already refreshed the token, use the new token immediately
                if (stored.accessToken != failedAccessToken) {
                    return@withLock response.request.withBearerToken(stored.accessToken)
                }

                // Request new tokens from the auth provider
                when (val refreshed = authProvider.refresh(stored.refreshToken)) {
                    is AppResult.Success -> {
                        sessionManager.onTokensRefreshed(stored.refreshToken, refreshed.data)
                        response.request.withBearerToken(refreshed.data.accessToken)
                    }

                    is AppResult.Failure -> {
                        // Force logout if the refresh error invalidates the session
                        if (refreshed.error.endsSession()) {
                            sessionManager.forceLogout()
                        }
                        null
                    }
                }
            }
        }
    }

    /** Extracts the bearer token from the Authorization header, or `null` when it is absent. */
    private fun Request.bearerToken(): String? = header(AUTHORIZATION_HEADER)
        ?.takeIf { it.startsWith(BEARER_PREFIX) }
        ?.removePrefix(BEARER_PREFIX)
        ?.trim()
        ?.takeIf { it.isNotEmpty() }

    /** Checks if the request is targeting the token refresh/auth endpoint. */
    private fun Request.isTokenEndpoint(): Boolean = url.encodedPath.endsWith(TOKEN_ENDPOINT_PATH)

    /** Counts previous attempts by inspecting prior responses in the chain. */
    private fun Response.countAttempts(): Int {
        var attempts = 1
        var previous = priorResponse
        while (previous != null) {
            attempts++
            previous = previous.priorResponse
        }
        return attempts
    }

    /** Returns a copy of the request with [accessToken] set in the Authorization header. */
    private fun Request.withBearerToken(accessToken: String): Request = newBuilder()
        .header(AUTHORIZATION_HEADER, BEARER_PREFIX + accessToken)
        .build()

    /** Determines whether an error indicates the session has expired and requires logout. */
    private fun AppError.endsSession(): Boolean = when (this) {
        is AppError.Unauthorized,
        is AppError.SessionExpired,
        is AppError.InvalidCredentials,
            -> true

        else -> false
    }

    private companion object {
        /** The initial call plus one retry. */
        const val MAX_ATTEMPTS = 1

        /** Path fragment that identifies the Keycloak token endpoint (§4.2). */
        const val TOKEN_ENDPOINT_PATH = "/protocol/openid-connect/token"
    }
}
