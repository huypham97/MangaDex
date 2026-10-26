package com.waka.comic.core.model

import androidx.compose.runtime.Immutable

/**
 * Truyện trong danh sách/lưới (Browse, Search). Tách khỏi [Manga] (Home đang dùng, không đổi).
 * [follows] và [ratingAverage] lấy từ statistics batch (Browse); null nếu thiếu hoặc lỗi.
 */
@Immutable
data class MangaListItem(
    val id: String,
    val title: String,
    val cover: CoverRef? = null,
    val authors: List<AuthorRef> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val status: MangaStatus? = null,
    val follows: Int? = null,
    val ratingAverage: Double? = null,
    val contentRating: ContentRating? = null,
    val lastChapter: String? = null,
)
