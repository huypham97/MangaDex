package com.huypq.mangadex.feature.auth

/** One-shot outcomes of the login screen. */
sealed interface LoginEvent {

    /** Credentials were accepted and the session is now stored. */
    data object Success : LoginEvent
}