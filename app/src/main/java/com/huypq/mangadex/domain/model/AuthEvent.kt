package com.huypq.mangadex.domain.model

/**
 * Events emitted when the auth state changes in a way the UI has to react to.
 */
sealed interface AuthEvent {

    /** The refresh token was rejected or revoked: the session ended without the reader asking. */
    data object SessionExpired : AuthEvent
}
