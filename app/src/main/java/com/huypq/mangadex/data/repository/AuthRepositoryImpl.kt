package com.huypq.mangadex.data.repository

import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.domain.model.AuthEvent
import com.huypq.mangadex.domain.model.AuthState
import com.huypq.mangadex.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Adapter that exposes the [SessionManager] through the domain [AuthRepository] interface. */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val sessionManager: SessionManager,
): AuthRepository {

    /** Mirrors the session manager's current auth state. */
    override val authState: StateFlow<AuthState> = sessionManager.authState

    /** Mirrors the session manager's one-shot auth events. */
    override val authEvents: Flow<AuthEvent> = sessionManager.events
}