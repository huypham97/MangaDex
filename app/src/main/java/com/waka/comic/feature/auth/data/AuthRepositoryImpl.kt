package com.waka.comic.feature.auth.data

import com.waka.comic.core.auth.AuthProvider
import com.waka.comic.core.common.Resource
import com.waka.comic.core.common.map
import com.waka.comic.core.common.safeApiCall
import com.waka.comic.core.session.AuthTokens
import com.waka.comic.feature.auth.data.mapper.toDomain
import com.waka.comic.feature.auth.domain.model.UserProfile
import com.waka.comic.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

/** Cài đặt [AuthRepository]: đăng nhập qua [AuthProvider], profile qua [AuthApi] (lỗi chuẩn hoá bởi `safeApiCall`). */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authProvider: AuthProvider,
    private val api: AuthApi,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Resource<AuthTokens> =
        authProvider.login(username, password)

    override suspend fun getMe(): Resource<UserProfile> = safeApiCall { api.me() }.map { it.toDomain() }
}
