package com.huypq.mangadex.domain.usecase.profile

import com.huypq.mangadex.core.auth.SessionManager
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.domain.model.User
import com.huypq.mangadex.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loads the signed-in user's profile and mirrors it into the session so the rest of the app can
 * read it. Used when the profile screen opens or refreshes.
 */
@Singleton
class LoadProfileUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager,
) {

    /** Returns the fetched profile; the session is updated only when the load succeeds. */
    suspend operator fun invoke(): AppResult<User> {
        val profile = userRepository.getMe()
        if (profile is AppResult.Success) {
            sessionManager.updateUser(profile.data)
        }
        return profile
    }
}