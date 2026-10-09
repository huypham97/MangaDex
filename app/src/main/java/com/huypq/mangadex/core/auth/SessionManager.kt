package com.huypq.mangadex.core.auth

import com.huypq.mangadex.domain.model.AuthEvent
import com.huypq.mangadex.domain.model.AuthState
import com.huypq.mangadex.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Single source of truth for the signed-in state. It keeps the current token pair in memory,
 * mirrors that state to the UI through [authState], and publishes one-shot [events] such as an
 * unexpected session expiry.
 */
interface SessionManager {

    /** Current authentication state; updated whenever the tokens or the user change. */
    val authState: StateFlow<AuthState>

    /** One-shot auth events (for example [AuthEvent.SessionExpired]) for the UI to consume. */
    val events: Flow<AuthEvent>

    /** The token pair held in memory, or `null` when signed out. */
    fun currentTokens(): AuthTokens?

    /** Records a successful sign-in and persists [tokens]. */
    suspend fun onLoggedIn(tokens: AuthTokens)

    /**
     * Stores a refreshed pair, but only when [usedRefreshToken] still matches the session, so a
     * refresh that finishes after sign-out cannot resurrect the old session.
     */
    suspend fun onTokensRefreshed(usedRefreshToken: String, tokens: AuthTokens)

    /** Caches the profile of the signed-in user; pass `null` to clear it. */
    suspend fun updateUser(user: User?)

    /** Clears the session because the user asked to sign out. */
    suspend fun logout()

    /** Clears the session because the server rejected it, then emits [AuthEvent.SessionExpired]. */
    fun forceLogout()
}