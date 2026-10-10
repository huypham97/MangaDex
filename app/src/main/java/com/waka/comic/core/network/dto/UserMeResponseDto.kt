package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/**
 * Response `GET /user/me`. Chỉ khai báo field có trong api.yaml
 * (`id`, `attributes.username/roles/version`). Không có email/avatar.
 */
@Serializable
data class UserMeResponseDto(
    val result: String? = null,
    val response: String? = null,
    val data: UserDataDto,
)

@Serializable
data class UserDataDto(
    val id: String,
    val type: String? = null,
    val attributes: UserAttributesDto,
)

@Serializable
data class UserAttributesDto(
    val username: String,
    val roles: List<String> = emptyList(),
    val version: Int? = null,
)
