package com.waka.comic.core.network.dto

import com.waka.comic.core.model.Chapter
import kotlinx.serialization.Serializable

/** Response của `GET /manga/{id}/feed`. */
@Serializable
data class ChapterFeedResponseDto(
    val data: List<ChapterDto> = emptyList(),
    val total: Int = 0,
)

@Serializable
data class ChapterDto(
    val id: String,
    val attributes: ChapterAttributesDto = ChapterAttributesDto(),
)

@Serializable
data class ChapterAttributesDto(
    val title: String? = null,
    val volume: String? = null,
    val chapter: String? = null,
    val pages: Int = 0,
    val externalUrl: String? = null,
    val isUnavailable: Boolean = false,
    val translatedLanguage: String? = null,
)

/** Response của `GET /manga/{id}/read`: danh sách id chương đã đánh dấu đã đọc. */
@Serializable
data class ReadMarkersResponseDto(val data: List<String> = emptyList())

fun ChapterDto.toDomain() = Chapter(
    id = id,
    volume = attributes.volume?.takeIf { it.isNotBlank() },
    number = attributes.chapter?.takeIf { it.isNotBlank() },
    title = attributes.title?.takeIf { it.isNotBlank() },
    pages = attributes.pages,
    externalUrl = attributes.externalUrl?.takeIf { it.isNotBlank() },
    isUnavailable = attributes.isUnavailable,
    language = attributes.translatedLanguage,
)