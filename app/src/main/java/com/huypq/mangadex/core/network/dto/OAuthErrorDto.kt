package com.huypq.mangadex.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Error body returned by the OAuth token endpoint.
 *
 * @property error OAuth error code, e.g. `invalid_grant`.
 * @property errorDescription optional human-readable explanation.
 */
@Serializable
data class OAuthErrorDto(
    @SerialName("error") val error: String? = null,
    @SerialName("error_description") val errorDescription: String? = null,
)
