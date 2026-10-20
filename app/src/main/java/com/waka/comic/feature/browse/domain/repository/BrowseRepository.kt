package com.waka.comic.feature.browse.domain.repository

import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.core.model.Tag
import com.waka.comic.feature.browse.domain.model.BrowseQuery
import kotlinx.coroutines.flow.Flow

interface BrowseRepository {
    /** Mỗi [query] mới là một `Pager` mới (offset về 0). */
    fun getMangaPage(query: BrowseQuery): Flow<PagingData<MangaListItem>>

    /** Chỉ tag `group = genre`, sắp theo tên (Q7). */
    suspend fun getGenreTags(): Resource<List<Tag>>
}