package com.waka.comic.feature.author.domain.repository

import com.waka.comic.core.common.Resource
import com.waka.comic.feature.author.domain.model.AuthorProfile
import com.waka.comic.feature.author.domain.model.AuthorWorks

interface AuthorRepository {
    /** Hồ sơ (public, không token). 404/403/429/... → [Resource.Error]. */
    suspend fun getAuthor(id: String): Resource<AuthorProfile>

    /** Tác phẩm: `GET /manga?authorOrArtist=` (Q23), phân trang, không gọi statistics. */
    fun getWorks(authorId: String): AuthorWorks
}
