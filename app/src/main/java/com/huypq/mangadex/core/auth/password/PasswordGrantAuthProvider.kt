package com.huypq.mangadex.core.auth.password

import com.huypq.mangadex.core.auth.AuthProvider
import com.huypq.mangadex.core.auth.AuthTokens
import com.huypq.mangadex.core.auth.ClientConfig
import com.huypq.mangadex.core.common.AppError
import com.huypq.mangadex.core.common.AppResult
import com.huypq.mangadex.core.common.Logger
import com.huypq.mangadex.core.network.AuthServer
import com.huypq.mangadex.core.network.SafeApiCall
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [AuthProvider] that uses the OAuth password grant, the only sign-in flow a MangaDex Personal
 * Client supports.
 */
@Singleton
class PasswordGrantAuthProvider @Inject constructor(
    @AuthServer private val api: AuthTokenApi,
    private val clientConfig: ClientConfig,
    private val safeApiCall: SafeApiCall,
    private val logger: Logger,
) : AuthProvider {

    override suspend fun login(
        username: String,
        password: String
    ): AppResult<AuthTokens> {
        if (!clientConfig.isConfigured) return notConfigured("Login")

        val response = safeApiCall {
            api.login(
                grantType = GRANT_TYPE_PASSWORD,
                username = username,
                password = password,
                clientId = clientConfig.clientId,
                clientSecret = clientConfig.clientSecret,
            )
        }

        return response.mapTokens { it.toAuthTokens(refreshTokenFallback = null) }
    }

    override suspend fun refresh(refreshToken: String): AppResult<AuthTokens> {
        if (!clientConfig.isConfigured) return notConfigured("Refresh")

        val response = safeApiCall {
            api.refresh(
                grantType = GRANT_TYPE_REFRESH_TOKEN,
                refreshToken = refreshToken,
                clientId = clientConfig.clientId,
                clientSecret = clientConfig.clientSecret,
            )
        }

        return response.mapTokens { dto ->
            dto.toAuthTokens(refreshTokenFallback = refreshToken)
        }.reclassifyDeadRefreshToken()
    }

    private fun notConfigured(action: String): AppResult<AuthTokens> {
        logger.w(TAG, "$action blocked: ${clientConfig.missingCredentialNames()} are missing.")
        return AppResult.Failure(AppError.ClientConfig())
    }

    /** Applies [map] to the payload only when the API call succeeded. */
    private fun AppResult<TokenResponseDto>.mapTokens(
        map: (TokenResponseDto) -> AppResult<AuthTokens>,
    ): AppResult<AuthTokens> = when (this) {
        is AppResult.Success -> map(data)
        is AppResult.Failure -> this
    }

    /** Builds a token pair, falling back to the previous refresh token when none is returned. */
    private fun TokenResponseDto.toAuthTokens(refreshTokenFallback: String?): AppResult<AuthTokens> {
        val usableRefreshToken = refreshToken?.takeIf { it.isNotBlank() }
            ?: refreshTokenFallback?.takeIf { it.isNotBlank() } ?: run {
                logger.w(TAG, "Token response carried neither a refresh token nor a reusable one.")
                return AppResult.Failure(AppError.Serialization())
            }
        return AppResult.Success(
            AuthTokens(
                accessToken = accessToken,
                refreshToken = usableRefreshToken,
            )
        )
    }

    /** A refresh rejected as invalid or unauthorized means the session is over for good. */
    private fun AppResult<AuthTokens>.reclassifyDeadRefreshToken(): AppResult<AuthTokens> =
        when ((this as? AppResult.Failure)?.error) {
            is AppError.InvalidCredentials,
            is AppError.Unauthorized,
                -> AppResult.Failure(AppError.SessionExpired)

            else -> this
        }

    /** Names of the build fields that are blank, used only in the log message. */
    private fun ClientConfig.missingCredentialNames(): String = buildList {
        if (clientId.isBlank()) add("CLIENT_ID")
        if (clientSecret.isBlank()) add("CLIENT_SECRET")
    }.joinToString(separator = "and ")

    private companion object {
        const val TAG = "PasswordGrantAuth"
        const val GRANT_TYPE_PASSWORD = "password"
        const val GRANT_TYPE_REFRESH_TOKEN = "refresh_token"
    }
}
