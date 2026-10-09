package com.huypq.mangadex.core.auth.password

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Raw token response returned by the Auth Server.
 *
 * @property accessToken short-lived bearer token.
 * @property refreshToken new refresh token; some responses omit it, in which case the caller keeps
 *                       using the previous one.
 */
@Serializable
data class TokenResponseDto(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String? = null,
)
