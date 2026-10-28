package com.waka.comic.feature.library.domain.repository

import androidx.paging.PagingData
import com.waka.comic.core.model.MangaListItem
import com.waka.comic.feature.library.domain.model.ReadingItem
import kotlinx.coroutines.flow.Flow

interface LibraryRepository {
    /** Truyện đang theo dõi (cần đăng nhập), phân trang, đã lọc rating. Chỉ gọi khi LoggedIn. */
    fun getFollowing(): Flow<PagingData<MangaListItem>>

    fun observeReading(userId: String): Flow<List<ReadingItem>>

    /** Chỉ xoá trong Room (D4), không gọi API xoá read marker. */
    suspend fun removeFromReading(userId: String, mangaIds: List<String>)
}
