package com.huypq.mangadex.domain.repository

import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.domain.model.User

/** Access to the profile of the currently signed-in user. */
interface UserRepository {

    /** Loads the signed-in user's profile, or fails with a typed [AppResult] error. */
    suspend fun getMe(): AppResult<User>
}