package com.waka.comic.feature.detail.presentation.model

import androidx.compose.runtime.Immutable
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.MangaStatus

/** Dữ liệu hiển thị của khối thông tin truyện (URL ảnh đã ghép sẵn, UI không biết `ImageUrlBuilder`). */
@Immutable
data class MangaDetailUi(
    val id: String,
    val title: String,
    val description: String?,
    val status: MangaStatus?,
    val tags: List<String>,
    val authors: List<AuthorRef>,
    val coverUrl: String?,
    val lastChapter: String?,
)
