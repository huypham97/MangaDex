package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/** Response của `GET /manga/tag`. Tái dùng [TagDto] (id + name + group). */
@Serializable
data class TagListResponseDto(val data: List<TagDto> = emptyList())

/** Response của `GET /author`. */
@Serializable
data class AuthorListResponseDto(
    val data: List<AuthorDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class AuthorDto(
    val id: String,
    val attributes: AuthorAttributesDto = AuthorAttributesDto(),
)

/** [imageUrl] có trong schema `AuthorAttributes` của api.yaml (nullable). */
@Serializable
data class AuthorAttributesDto(
    val name: String = "",
    val imageUrl: String? = null,
)
