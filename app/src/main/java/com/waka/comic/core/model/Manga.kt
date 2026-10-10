package com.waka.comic.core.model

import androidx.compose.runtime.Immutable

/** Ảnh bìa: chỉ giữ tên file; URL được ghép ở `ImageUrlBuilder` (một chỗ duy nhất, xem [CẦN CHỐT] R5). */
@Immutable
data class CoverRef(val mangaId: String, val fileName: String)

@Immutable
data class AuthorRef(val id: String, val name: String)

/** Truyện dùng cho Home/Catalog/Search (rút gọn: chỉ field đã dùng). Tiêu đề đã được chọn ngôn ngữ. */
@Immutable
data class Manga(
    val id: String,
    val title: String,
    val authors: List<AuthorRef> = emptyList(),
    val cover: CoverRef? = null,
)
