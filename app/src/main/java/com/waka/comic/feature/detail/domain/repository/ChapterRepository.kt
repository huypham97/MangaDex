package com.waka.comic.feature.detail.domain.repository

import androidx.paging.PagingData
import com.waka.comic.core.common.Resource
import com.waka.comic.core.model.Chapter
import com.waka.comic.feature.detail.domain.model.ChapterEdges
import com.waka.comic.feature.detail.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface ChapterRepository {

    /**
     * Danh sách chương phân trang (100/trang). Ngôn ngữ chọn một lần ở trang đầu: vi → en → mọi ngôn ngữ
     * (mức đầu tiên có chương). [onTotal] báo tổng số chương theo server mỗi khi tải trang đầu xong.
     */
    fun getChapterFeed(
        mangaId: String,
        sort: SortOrder,
        onTotal: (Int) -> Unit,
    ): Flow<PagingData<Chapter>>

    suspend fun getChapterEdges(mangaId: String): Resource<ChapterEdges>

    /** Id các chương đã đọc. Cần đăng nhập; chỉ gọi khi LoggedIn. */
    suspend fun getReadChapterIds(mangaId: String): Resource<List<String>>
}