package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/** Response của `GET /manga/tag`. Tái dùng [TagDto] (id + name + group). */
@Serializable
data class TagListResponseDto(val data: List<TagDto> = emptyList())