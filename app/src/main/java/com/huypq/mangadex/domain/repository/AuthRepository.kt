package com.huypq.mangadex.domain.repository

import com.huypq.mangadex.domain.model.AuthEvent
import com.huypq.mangadex.domain.model.AuthState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Read-only view of the authentication state for the domain and UI layers.
 */
interface AuthRepository {

    /** Current authentication state; observers recompose when it changes. */
    val authState: StateFlow<AuthState>

    /** One-shot auth events, such as a session that expired while in use. */
    val authEvents: Flow<AuthEvent>
}