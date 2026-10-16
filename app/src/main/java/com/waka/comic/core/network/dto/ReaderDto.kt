package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/** Response của `GET /chapter/{id}`. */
@Serializable
data class ChapterEntityResponseDto(val data: ChapterDto)

/** Response của `GET /at-home/server/{chapterId}`. */
@Serializable
data class AtHomeResponseDto(
    val baseUrl: String,
    val chapter: AtHomeChapterDto,
)

@Serializable
data class AtHomeChapterDto(
    val hash: String,
    val data: List<String> = emptyList(),
    val dataServer: List<String> = emptyList(),
)
