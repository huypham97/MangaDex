package com.huypq.mangadex.domain.usecase.auth

import com.huypq.mangadex.core.auth.AuthProvider
import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.common.ApplicationScope
import com.huypq.mangadex.core.common.Logger
import com.huypq.mangadex.domain.repository.UserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Signs the user in: exchanges credentials for tokens, records the session, then loads the profile
 * in the background so a slow request never blocks the login screen.
 */
@Singleton
class LoginUseCase @Inject constructor(
    private val authProvider: AuthProvider,
    private val sessionManager: SessionManager,
    private val userRepository: UserRepository,
    @ApplicationScope private val applicationScope: CoroutineScope,
    private val logger: Logger,
) {

    /** Returns success once the session is stored, or the provider's failure unchanged. */
    suspend operator fun invoke(username: String, password: String): AppResult<Unit> {
        val session = when (val result = authProvider.login(username, password)) {
            is AppResult.Failure -> return result

            is AppResult.Success -> result.data
        }

        sessionManager.onLoggedIn(session)

        applicationScope.launch { refreshProfileInBackground() }

        return AppResult.Success(Unit)
    }

    /** Best-effort profile load after sign-in; a failure only leaves `user` as `null`. */
    private suspend fun refreshProfileInBackground() {
        try {
            when (val profile = userRepository.getMe()) {
                is AppResult.Success -> sessionManager.updateUser(profile.data)
                is AppResult.Failure -> logger.w(
                    TAG,
                    "Signed in, but GET /user/me failed (${profile.error::class.simpleName}). " +
                            "Staying LoggedIn with user = null (D12).",
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (unexpected: Throwable) {
            logger.w(TAG, "Signed in, but the profile lookup crashed (D12).", unexpected)
        }
    }

    private companion object {
        const val TAG = "LoginUseCase"
    }
}