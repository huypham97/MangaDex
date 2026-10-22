package com.waka.comic.feature.library.domain.repository

import androidx.paging.PagingData
import com.waka.comic.core.model.MangaListItem
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    /** Truyện đang theo dõi (cần đăng nhập), phân trang, đã lọc rating. Chỉ gọi khi LoggedIn. */
    fun getFollowing(): Flow<PagingData<MangaListItem>>
}
