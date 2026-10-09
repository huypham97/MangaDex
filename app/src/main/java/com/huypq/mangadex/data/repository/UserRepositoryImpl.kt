package com.huypq.mangadex.data.repository

import com.huypq.mangadex.core.common.AppError
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.network.SafeApiCall
import com.huypq.mangadex.data.mapper.toDomain
import com.huypq.mangadex.data.remote.api.UserApi
import com.huypq.mangadex.domain.model.User
import com.huypq.mangadex.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default [UserRepository]. Fetches the profile through [UserApi] and unwraps the API envelope.
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userApi: UserApi,
    private val safeApiCall: SafeApiCall,
) : UserRepository {

    override suspend fun getMe(): AppResult<User> {
        val response = safeApiCall { userApi.getMe() }

        return when (response) {
            // The API wraps the user in a "data" envelope; a missing payload is a schema mismatch.
            is AppResult.Success -> response.data.data?.let { AppResult.Success(it.toDomain()) }
                ?: AppResult.Failure(AppError.Serialization())

            is AppResult.Failure -> response
        }
    }
}