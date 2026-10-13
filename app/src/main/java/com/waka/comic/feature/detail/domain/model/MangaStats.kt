package com.waka.comic.feature.detail.domain.model

import androidx.compose.runtime.Immutable

/** [ratingAverage] null khi chưa có đánh giá. */
@Immutable
data class MangaStats(val follows: Int, val ratingAverage: Double?)