package com.huypq.mangadex.domain.usecase.auth

import com.huypq.mangadex.core.auth.SessionManager
import javax.inject.Inject
import javax.inject.Singleton

/** Ends the current session at the user's request. */
@Singleton
class LogoutUseCase @Inject constructor(
    private val sessionManager: SessionManager,
) {
    /** Clears the stored and in-memory session. */
    suspend operator fun invoke() {

        sessionManager.logout()
    }
}