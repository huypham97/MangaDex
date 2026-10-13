package com.waka.comic.feature.detail.domain.model

import androidx.compose.runtime.Immutable
import com.waka.comic.core.model.AuthorRef
import com.waka.comic.core.model.CoverRef
import com.waka.comic.core.model.MangaStatus
import com.waka.comic.core.model.Tag

@Immutable
data class MangaDetail(
    val id: String,
    val title: String,
    val description: String?,
    val status: MangaStatus?,
    val tags: List<Tag>,
    val authors: List<AuthorRef>,
    val cover: CoverRef?,
    val lastChapter: String?,
)
