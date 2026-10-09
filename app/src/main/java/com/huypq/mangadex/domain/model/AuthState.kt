package com.huypq.mangadex.domain.model

/**
 * High-level authentication state of the app.
 */
sealed interface AuthState {

    /** The stored session has not been checked yet; show a loading state. */
    data object Initializing : AuthState

    /** No usable session; public content is still available, protected tabs are not. */
    data object LoggedOut : AuthState

    /**
     * A usable token pair exists.
     *
     * @property user cached profile, or `null` until the profile has been fetched.
     */
    data class LoggedIn(val user: User?) : AuthState
}