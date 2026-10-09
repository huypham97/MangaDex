package com.huypq.mangadex.core.auth

import com.huypq.mangadex.core.common.AppResult

/**
 * Contract for turning user credentials (or a refresh token) into a usable token pair.
 * The only production implementation is
 * [com.huypq.mangadex.core.auth.password.PasswordGrantAuthProvider].
 */
interface AuthProvider {

    /** Signs in with a username and password and returns a fresh token pair. */
    suspend fun login(username: String, password: String): AppResult<AuthTokens>

    /** Exchanges a still-valid refresh token for a new token pair. */
    suspend fun refresh(refreshToken: String): AppResult<AuthTokens>

}
