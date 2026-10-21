package com.waka.comic.feature.search.domain.model

/** Tác giả trong kết quả tìm kiếm. [imageUrl] có thể null/rỗng → avatar placeholder. */
data class AuthorItem(val id: String, val name: String, val imageUrl: String?)
