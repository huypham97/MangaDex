package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Response lỗi chuẩn của MangaDex: `{ "result": "error", "errors": [...] }`. */
@Serializable
data class ApiErrorResponseDto(
    val result: String? = null,
    val errors: List<ApiErrorDto> = emptyList(),
)

@Serializable
data class ApiErrorDto(
    val id: String? = null,
    val status: Int? = null,
    val title: String? = null,
    val detail: String? = null,
    val context: JsonElement? = null,
)
