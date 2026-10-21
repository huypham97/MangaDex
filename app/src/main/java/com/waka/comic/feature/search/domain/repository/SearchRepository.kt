package com.waka.comic.feature.search.domain.repository

import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.feature.search.domain.model.AuthorItem
import kotlinx.coroutines.flow.Flow

interface SearchRepository {
    /** Gợi ý theo tiêu đề, tối đa [limit] truyện, xếp theo độ liên quan. */
    suspend fun suggest(query: String, limit: Int = 10): Resource<List<MangaListItem>>

    /** Kết quả truyện phân trang, `order[relevance]=desc`. */
    fun searchManga(query: String): Flow<PagingData<MangaListItem>>

    fun searchAuthors(query: String): Flow<PagingData<AuthorItem>>
}