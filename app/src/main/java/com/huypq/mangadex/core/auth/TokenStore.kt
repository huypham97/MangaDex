package com.huypq.mangadex.core.auth

/**
 * A token pair issued by the Auth Server.
 *
 * @property accessToken short-lived token attached to API requests.
 * @property refreshToken long-lived token used to obtain a new pair.
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
) {
    /** Masks both tokens so they can never leak into a log or crash report. */
    override fun toString(): String = "AuthTokens(accessToken=***, refreshToken=***)"
}

/**
 * Persists the current [AuthTokens]. Production storage is
 * [EncryptedTokenStore], which never writes the tokens in plaintext.
 */
interface TokenStore {
    /** Returns the stored pair, or `null` when nothing is stored or it cannot be read. */
    suspend fun read(): AuthTokens?

    /** Stores [tokens], replacing any previously stored pair. */
    suspend fun save(tokens: AuthTokens)

    /** Removes the stored pair. */
    suspend fun clear()
}