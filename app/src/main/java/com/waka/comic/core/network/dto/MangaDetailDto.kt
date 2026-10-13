package com.waka.comic.core.network.dto

import kotlinx.serialization.Serializable

/** Response của `GET /manga/{id}`. */
@Serializable
data class MangaEntityResponseDto(val data: MangaDto)

/** Response của `GET /statistics/manga/{uuid}`: map theo uuid truyện. */
@Serializable
data class StatisticsResponseDto(val statistics: Map<String, StatisticsDetailDto> = emptyMap())

@Serializable
data class StatisticsDetailDto(
    val follows: Int = 0,
    val rating: RatingDto = RatingDto(),
)

/** [average] null khi chưa có ai chấm điểm. */
@Serializable
data class RatingDto(val average: Double? = null)

/** Response của `GET /manga/{id}/feed`; chỉ cần [total]. */
@Serializable
data class ChapterFeedResponseDto(val total: Int = 0)