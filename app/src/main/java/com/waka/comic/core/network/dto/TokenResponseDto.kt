package com.waka.comic.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response của token endpoint (Auth Server, OAuth 2.0). Chỉ khai báo field app dùng; field lạ
 * (`expires_in`, `token_type`, `scope`...) bị bỏ qua. `refresh_token` có thể vắng khi refresh
 * (Needs Clarification: server có xoay vòng refresh token hay không).
 */
@Serializable
data class TokenResponseDto(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String? = null,
)

/** Lỗi OAuth chuẩn của Auth Server: `{ "error": "invalid_grant", "error_description": "..." }`. */
@Serializable
data class OAuthErrorDto(
    val error: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
)
