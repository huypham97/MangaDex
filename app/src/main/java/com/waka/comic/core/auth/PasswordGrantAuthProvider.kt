package com.waka.comic.core.auth

import com.waka.comic.core.common.AppError
import com.waka.comic.core.common.Resource
import com.waka.comic.core.network.ErrorMapper
import com.waka.comic.core.network.dto.TokenResponseDto
import com.waka.comic.core.session.AuthTokens
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

/** OAuth 2.0 `grant_type=password` / `refresh_token` với Personal Client (PBI-01, PBI-04). */
@Singleton
class PasswordGrantAuthProvider @Inject constructor(
    private val api: AuthServerApi,
    private val config: ClientConfig,
) : AuthProvider {

    override suspend fun login(username: String, password: String): Resource<AuthTokens> {
        if (!config.isConfigured) return Resource.Error(AppError.ClientConfig)
        return try {
            val response = api.passwordGrant(
                grantType = GRANT_PASSWORD,
                clientId = config.clientId,
                clientSecret = config.clientSecret,
                username = username,
                password = password,
            )
            response.toTokens(fallbackRefreshToken = null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(ErrorMapper.mapOAuth(e))
        }
    }

    override suspend fun refresh(refreshToken: String): Resource<AuthTokens> {
        if (!config.isConfigured) return Resource.Error(AppError.ClientConfig)
        return try {
            val response = api.refreshGrant(
                grantType = GRANT_REFRESH,
                clientId = config.clientId,
                clientSecret = config.clientSecret,
                refreshToken = refreshToken,
            )
            response.toTokens(fallbackRefreshToken = refreshToken)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() in REJECTED_CODES) Resource.Error(AppError.SessionExpired) else Resource.Error(ErrorMapper.mapOAuth(e))
        } catch (e: Exception) {
            Resource.Error(ErrorMapper.mapOAuth(e))
        }
    }

    /** Thiếu `access_token`/`refresh_token` → lỗi (không lưu token rỗng). Refresh không trả token mới → giữ token cũ. */
    private fun TokenResponseDto.toTokens(fallbackRefreshToken: String?): Resource<AuthTokens> {
        val refresh = refreshToken?.takeIf { it.isNotBlank() } ?: fallbackRefreshToken
        return if (accessToken.isBlank() || refresh == null) {
            Resource.Error(AppError.Unknown(IllegalStateException("Token response is missing access_token or refresh_token")))
        } else {
            Resource.Success(AuthTokens(accessToken = accessToken, refreshToken = refresh))
        }
    }

    private companion object {
        const val GRANT_PASSWORD = "password"
        const val GRANT_REFRESH = "refresh_token"
        val REJECTED_CODES = setOf(400, 401, 403)
    }
}
