package com.waka.comic.feature.author.domain.model

/** Hồ sơ tác giả. [biography] đã chọn ngôn ngữ (vi → en → bất kỳ), rỗng → null. [imageUrl] rỗng → null. */
data class AuthorProfile(
    val id: String,
    val name: String,
    val imageUrl: String?,
    val biography: String?,
)
