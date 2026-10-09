package com.huypq.mangadex.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Envelope the MangaDex API uses for errors.
 *
 * @property result overall outcome string, e.g. `error`.
 * @property errors individual problems reported by the server.
 */
@Serializable
data class ErrorResponseDto(
    @SerialName("result") val result: String? = null,
    @SerialName("errors") val errors: List<ErrorItemDto> = emptyList(),
)

/**
 * One entry of the MangaDex API `errors` array.
 *
 * @property id error code.
 * @property status HTTP status that produced the error.
 * @property title short summary.
 * @property detail human-readable explanation; preferred over [title] when present.
 * @property context extra key/value details, when the API sends any.
 */
@Serializable
data class ErrorItemDto(
    @SerialName("id") val id: String? = null,
    @SerialName("status") val status: Int? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("detail") val detail: String? = null,
    @SerialName("context") val context: Map<String, String>? = null,
)

/**
 * Envelope the MangaDex API uses for single-entity responses.
 *
 * @param T type of the `data` payload.
 * @property result overall outcome string, e.g. `ok`.
 * @property data the entity, when the server returned one.
 */
@Serializable
data class EntityResponseDto<T>(
    @SerialName("result") val result: String? = null,
    @SerialName("data") val data: T? = null,
)
