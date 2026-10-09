package com.huypq.mangadex.core.auth

import com.huypq.mangadex.core.common.ApplicationScope
import com.huypq.mangadex.core.common.Logger
import com.huypq.mangadex.domain.model.AuthEvent
import com.huypq.mangadex.domain.model.AuthState
import com.huypq.mangadex.domain.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default [SessionManager]. It restores any persisted token pair once at startup, serializes all
 * writes with a [Mutex], and derives [authState] from the current tokens and user.
 */
@Singleton
class SessionManagerImpl @Inject constructor(
    private val tokenStore: TokenStore,
    @ApplicationScope private val scope: CoroutineScope,
    private val logger: Logger,
) : SessionManager {

    /** Serializes every change to the in-memory and persisted token pair. */
    private val writeMutex = Mutex()

    /** Guards [restoreSession] so the stored pair is read at most once per process. */
    private val restored = AtomicBoolean(false)

    /** Guards [forceLogout] so several 401s at once only clear the session once. */
    private val clearing = androidx.room.concurrent.AtomicBoolean(false)

    /** In-memory token pair; the source of truth for [authState]. */
    private val tokens = MutableStateFlow<AuthTokens?>(null)

    /** Cached profile of the signed-in user; refreshed by the repository. */
    private val user = MutableStateFlow<User?>(null)

    private val mutableAuthState = MutableStateFlow<AuthState>(AuthState.Initializing)

    override val authState: StateFlow<AuthState> = mutableAuthState.asStateFlow()

    private val mutableEvents = Channel<AuthEvent>(Channel.BUFFERED)

    override val events: Flow<AuthEvent> = mutableEvents.receiveAsFlow()

    override fun currentTokens(): AuthTokens? = tokens.value

    init {
        // Restore a previous session in the background; authState stays Initializing until then.
        scope.launch { restoreSession() }
    }

    /** Reads any stored token pair once and publishes the resulting state. */
    private suspend fun restoreSession() {
        if (!restored.compareAndSet(false, true)) return

        val stored = runCatching { tokenStore.read() }
            .onFailure { logger.w(TAG, "Could not read the stored token pair.", it) }
            .getOrNull()

        writeMutex.withLock {
            tokens.value = stored
            publish()
        }
    }

    override suspend fun onLoggedIn(tokens: AuthTokens) {
        persistAndStore(tokens)
        user.value = null
        publish()
    }

    override suspend fun onTokensRefreshed(
        usedRefreshToken: String,
        tokens: AuthTokens
    ) = writeMutex.withLock {
        if (this@SessionManagerImpl.tokens.value?.refreshToken != usedRefreshToken) {
            logger.w(TAG, "Discarding a refreshed token pair that belongs to a closed session.")
            return@withLock
        }

        persistAndStore(tokens)
        publish()
    }

    override suspend fun updateUser(user: User?) {
        this@SessionManagerImpl.user.value = user
        publish()
    }

    override suspend fun logout() {
        writeMutex.withLock { clearSession() }
    }

    override fun forceLogout() {
        if (!clearing.compareAndSet(false, true)) return
        scope.launch {
            try {
                writeMutex.withLock { clearSession() }
                mutableEvents.trySend(AuthEvent.SessionExpired)
            } finally {
                clearing.set(false)
            }
        }
    }

    private suspend fun persistAndStore(newTokens: AuthTokens) {
        tokens.value = newTokens
        runCatching { tokenStore.save(newTokens) }
            .onFailure {
                logger.w(
                    TAG,
                    "Could not persist the token pair; the session ends at the next launch.",
                    it,
                )
            }
    }

    /** Recomputes [authState] from the current token and user values. */
    private fun publish() {
        val currentTokens = tokens.value
        mutableAuthState.value = if (currentTokens == null) {
            AuthState.LoggedOut
        } else {
            AuthState.LoggedIn(user = user.value)
        }
    }

    private suspend fun clearSession() {
        tokens.value = null
        user.value = null

        runCatching { tokenStore.clear() }
            .onFailure { logger.w(TAG, "Could not erase the stored token pair.", it) }

        mutableAuthState.value = AuthState.LoggedOut

        // TODO: Clear database
    }

    private companion object {
        const val TAG = "SessionManager"
    }
}