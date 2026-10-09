package com.huypq.mangadex.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * API representation of a user.
 *
 * @property id unique user id.
 * @property type resource type returned by the API; not used by the app.
 * @property attributes the user's own fields.
 */
@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("type") val type: String? = null,
    @SerialName("attributes") val attributes: UserAttributesDto,
)

/**
 * Fields carried inside [UserDto.attributes].
 *
 * @property username display name of the user.
 * @property roles role names granted by the realm, e.g. `ROLE_USER`, `ROLE_ADMIN`.
 * @property version optimistic-concurrency marker used by the API; not used by the app.
 */
@Serializable
data class UserAttributesDto(
    @SerialName("username") val username: String,
    @SerialName("roles") val roles: List<String> = emptyList(),
    @SerialName("version") val version: Int? = null,
)